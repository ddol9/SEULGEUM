package com.ssafy.fintech.domain.report.infrastructure;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.fintech.domain.report.dto.queue.ReportFailedPayload;
import com.ssafy.fintech.domain.report.dto.queue.ReportInputPayload;
import com.ssafy.fintech.domain.report.dto.queue.ReportSuccessPayload;
import com.ssafy.fintech.domain.report.entity.DiagnosisReport;
import com.ssafy.fintech.domain.report.entity.enums.ReportStatus;
import com.ssafy.fintech.domain.report.repository.DiagnosisReportRepository;
import com.ssafy.fintech.domain.report.repository.ReportRedisRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportResultHandler {

	static final int MAX_RETRY_COUNT = 3;

	private final DiagnosisReportRepository diagnosisReportRepository;
	private final ReportRedisRepository reportRedisRepository;
	private final ObjectMapper objectMapper;

	@Transactional
	public void handleSuccess(String message) {
		try {
			ReportSuccessPayload payload = objectMapper.readValue(message, ReportSuccessPayload.class);
			UUID sessionId = UUID.fromString(payload.sessionId());

			DiagnosisReport report = diagnosisReportRepository.findBySessionId(sessionId)
				.orElse(null);

			if (report == null) {
				log.warn("[ReportResultHandler] DB에 보고서 레코드 없음. sessionId={}", sessionId);
				reportRedisRepository.removePending(sessionId);
				return;
			}

			if (report.getStatus() == ReportStatus.COMPLETED) {
				log.info("[ReportResultHandler] 이미 완료된 보고서. sessionId={}", sessionId);
				reportRedisRepository.removePending(sessionId);
				return;
			}

			if (report.getStatus() == ReportStatus.FAILED) {
				log.warn("[ReportResultHandler] FAILED 상태 보고서에 SUCCESS 메시지 수신 - 무시. sessionId={}", sessionId);
				reportRedisRepository.removePending(sessionId);
				return;
			}

			validateSuccessPayload(payload);
			report.changeFeedback(
				payload.finKnowFeedback(),
				payload.finActFeedback(),
				payload.finImpulseFeedback(),
				payload.finCheatFeedback(),
				payload.finAllFeedback());

			reportRedisRepository.removePending(sessionId);
			log.info("[ReportResultHandler] 보고서 feedback 저장 완료. sessionId={}", sessionId);
		} catch (Exception e) {
			log.error("[ReportResultHandler] SUCCESS 메시지 처리 실패. message={}", message, e);
		}
	}

	@Transactional
	public void markFailedBySessionId(UUID sessionId) {
		diagnosisReportRepository.findBySessionId(sessionId)
			.ifPresent(DiagnosisReport::markFailed);
		log.error("[ReportResultHandler] 타임아웃 최대 재시도 초과로 FAILED 전이. sessionId={}", sessionId);
	}

	@Transactional
	public void handleFailed(String message) {
		try {
			ReportFailedPayload payload = objectMapper.readValue(message, ReportFailedPayload.class);
			UUID sessionId = UUID.fromString(payload.sessionId());
			int retryCount = payload.retryCount();

			log.warn("[ReportResultHandler] AI 보고서 생성 실패. sessionId={}, errorCode={}, retryCount={}",
				sessionId, payload.errorCode(), retryCount);

			if (retryCount >= MAX_RETRY_COUNT) {
				log.error("[ReportResultHandler] 최대 재시도 초과. sessionId={}", sessionId);
				diagnosisReportRepository.findBySessionId(sessionId)
					.ifPresent(DiagnosisReport::markFailed);
				reportRedisRepository.removePending(sessionId);
				return;
			}

			String pendingPayloadJson = reportRedisRepository.getPendingPayload(sessionId);
			if (pendingPayloadJson == null) {
				log.warn("[ReportResultHandler] 재시도할 페이로드 없음. sessionId={}", sessionId);
				return;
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
			log.info("[ReportResultHandler] 재시도 요청 전송. sessionId={}, retryCount={}", sessionId, newRetryCount);
		} catch (Exception e) {
			log.error("[ReportResultHandler] FAILED 메시지 처리 실패. message={}", message, e);
		}
	}

	private void validateSuccessPayload(ReportSuccessPayload payload) {
		if (!hasText(payload.finKnowFeedback())
			|| !hasText(payload.finActFeedback())
			|| !hasText(payload.finImpulseFeedback())
			|| !hasText(payload.finCheatFeedback())
			|| !hasText(payload.finAllFeedback())) {
			throw new IllegalArgumentException("report success payload contains blank feedback");
		}
	}

	private boolean hasText(String value) {
		return value != null && !value.isBlank();
	}
}
