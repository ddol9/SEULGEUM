package com.ssafy.fintech.domain.report.infrastructure;

import java.util.Set;
import java.util.UUID;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.fintech.domain.report.dto.queue.ReportInputPayload;
import com.ssafy.fintech.domain.report.repository.ReportRedisRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReportTimeoutScheduler {

	private static final long TIMEOUT_MILLIS = 5 * 60 * 1000L;

	private final ReportRedisRepository reportRedisRepository;
	private final ReportResultHandler reportResultHandler;
	private final ObjectMapper objectMapper;

	@Scheduled(fixedDelay = 60_000)
	public void checkTimeouts() {
		Set<String> pendingKeys = reportRedisRepository.getAllPendingKeys();
		long now = System.currentTimeMillis();

		for (String key : pendingKeys) {
			try {
				UUID sessionId = reportRedisRepository.extractSessionIdFromPendingKey(key);
				long requestedAt = reportRedisRepository.getPendingRequestedAt(sessionId);
				if (requestedAt == 0L || (now - requestedAt) < TIMEOUT_MILLIS) {
					continue;
				}

				int retryCount = reportRedisRepository.getPendingRetryCount(sessionId);
				if (retryCount >= ReportResultHandler.MAX_RETRY_COUNT) {
					reportResultHandler.markFailedBySessionId(sessionId);
					reportRedisRepository.removePending(sessionId);
					continue;
				}

				String pendingPayloadJson = reportRedisRepository.getPendingPayload(sessionId);
				if (pendingPayloadJson == null) {
					reportRedisRepository.removePending(sessionId);
					continue;
				}

				ReportInputPayload original = objectMapper.readValue(pendingPayloadJson, ReportInputPayload.class);
				int newRetryCount = retryCount + 1;

				ReportInputPayload retryPayload = new ReportInputPayload(
					original.sessionId(),
					newRetryCount,
					original.finalBalance(),
					original.endingGrade(),
					original.impulseCount(),
					original.fraudCount(),
					original.financialBehaviorCount(),
					original.storyChoices(),
					original.quizResults());

				String retryJson = objectMapper.writeValueAsString(retryPayload);
				reportRedisRepository.updatePendingPayload(sessionId, retryJson, newRetryCount);
				reportRedisRepository.pushToInputQueue(retryJson);
				log.info("[ReportTimeoutScheduler] 타임아웃으로 재시도. sessionId={}, retryCount={}", sessionId,
					newRetryCount);
			} catch (Exception e) {
				log.error("[ReportTimeoutScheduler] 타임아웃 처리 중 오류. key={}", key, e);
			}
		}
	}
}
