package com.ssafy.fintech.domain.report.repository;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ReportRedisRepository {

	private static final String INPUT_QUEUE = "report:queue:input";
	private static final String SUCCESS_QUEUE = "report:queue:success";
	private static final String FAILED_QUEUE = "report:queue:failed";

	private static final String PENDING_KEY_PREFIX = "report:pending:";
	private static final String FIELD_REQUESTED_AT = "requestedAt";
	private static final String FIELD_PAYLOAD = "payload";
	private static final String FIELD_RETRY_COUNT = "retryCount";

	private static final long PENDING_TTL_SECONDS = 30 * 60L;
	private static final long BRPOP_TIMEOUT_SECONDS = 5L;

	private final StringRedisTemplate redisTemplate;

	public void pushToInputQueue(String payloadJson) {
		redisTemplate.opsForList().leftPush(INPUT_QUEUE, payloadJson);
	}

	public String popFromSuccessQueue() {
		var result = redisTemplate.opsForList().rightPop(SUCCESS_QUEUE, BRPOP_TIMEOUT_SECONDS, TimeUnit.SECONDS);
		return result;
	}

	public String popFromFailedQueue() {
		var result = redisTemplate.opsForList().rightPop(FAILED_QUEUE, BRPOP_TIMEOUT_SECONDS, TimeUnit.SECONDS);
		return result;
	}

	public void markPending(UUID sessionId, String payloadJson) {
		String key = pendingKey(sessionId);
		redisTemplate.<String, String>opsForHash().putAll(key, Map.of(
			FIELD_REQUESTED_AT, String.valueOf(System.currentTimeMillis()),
			FIELD_PAYLOAD, payloadJson,
			FIELD_RETRY_COUNT, "0"));
		redisTemplate.expire(key, PENDING_TTL_SECONDS, TimeUnit.SECONDS);
	}

	public boolean isPending(UUID sessionId) {
		return Boolean.TRUE.equals(redisTemplate.hasKey(pendingKey(sessionId)));
	}

	public String getPendingPayload(UUID sessionId) {
		return (String)redisTemplate.<String, String>opsForHash().get(pendingKey(sessionId), FIELD_PAYLOAD);
	}

	public int getPendingRetryCount(UUID sessionId) {
		String val = (String)redisTemplate.<String, String>opsForHash().get(pendingKey(sessionId), FIELD_RETRY_COUNT);
		return val == null ? 0 : Integer.parseInt(val);
	}

	public long getPendingRequestedAt(UUID sessionId) {
		String val = (String)redisTemplate.<String, String>opsForHash().get(pendingKey(sessionId),
			FIELD_REQUESTED_AT);
		return val == null ? 0L : Long.parseLong(val);
	}

	public void updatePendingPayload(UUID sessionId, String newPayloadJson, int newRetryCount) {
		String key = pendingKey(sessionId);
		redisTemplate.<String, String>opsForHash().putAll(key, Map.of(
			FIELD_PAYLOAD, newPayloadJson,
			FIELD_RETRY_COUNT, String.valueOf(newRetryCount),
			FIELD_REQUESTED_AT, String.valueOf(System.currentTimeMillis())));
		redisTemplate.expire(key, PENDING_TTL_SECONDS, TimeUnit.SECONDS);
	}

	public void removePending(UUID sessionId) {
		redisTemplate.delete(pendingKey(sessionId));
	}

	public Set<String> getAllPendingKeys() {
		Set<String> keys = redisTemplate.keys(PENDING_KEY_PREFIX + "*");
		return keys != null ? keys : Set.of();
	}

	public UUID extractSessionIdFromPendingKey(String pendingKey) {
		return UUID.fromString(pendingKey.substring(PENDING_KEY_PREFIX.length()));
	}

	private String pendingKey(UUID sessionId) {
		return PENDING_KEY_PREFIX + sessionId;
	}
}
