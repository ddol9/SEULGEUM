package com.ssafy.fintech.domain.quiz.repository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.quiz.dto.response.CachedQuizAnswerDto;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class QuizAnswerRedisRepository {

	private static final String QUIZ_ANSWER_KEY_FORMAT = "wb:session:%s:quiz:answer:%s";
	private static final String QUIZ_PENDING_KEY_FORMAT = "wb:session:%s:quiz:pending";
	private static final long TTL_DAYS = 7;

	private static final String FIELD_CHOICE_ID = "choiceId";
	private static final String FIELD_IS_CORRECT = "isCorrect";
	private static final long TTL_SECONDS = TTL_DAYS * 24 * 3600;

	/**
	 * Lua 스크립트로 첫 제출 판별 + 전체 저장을 원자적으로 처리.
	 *
	 * HSETNX(choiceId) 성공 시에만 isCorrect 저장, TTL 설정, pending 리스트 추가를 한 번에 실행.
	 * Redis 싱글 스레드 보장으로 Lua 실행 중 세이브 포인트 요청이 끼어들 수 없음.
	 *
	 * 반환값: 1 = 첫 제출, 0 = 중복 제출
	 */
	private static final String SAVE_ANSWER_SCRIPT = "if redis.call('HSETNX', KEYS[1], 'choiceId', ARGV[1]) == 1 then "
		+
		"    redis.call('HSET', KEYS[1], 'isCorrect', ARGV[2]) " +
		"    redis.call('EXPIRE', KEYS[1], ARGV[3]) " +
		"    redis.call('RPUSH', KEYS[2], ARGV[4]) " +
		"    redis.call('EXPIRE', KEYS[2], ARGV[3]) " +
		"    return 1 " +
		"end " +
		"return 0";

	private final StringRedisTemplate redisTemplate;

	public boolean saveQuizAnswer(UUID sessionId, UUID questionId, UUID choiceId, boolean isCorrect) {
		String answerKey = String.format(QUIZ_ANSWER_KEY_FORMAT, sessionId, questionId);
		String pendingKey = String.format(QUIZ_PENDING_KEY_FORMAT, sessionId);

		Long result = redisTemplate.execute(
			new DefaultRedisScript<>(SAVE_ANSWER_SCRIPT, Long.class),
			List.of(answerKey, pendingKey),
			choiceId.toString(),
			String.valueOf(isCorrect),
			String.valueOf(TTL_SECONDS),
			questionId.toString());

		return Long.valueOf(1).equals(result);
	}

	public List<UUID> getPendingQuestionIds(UUID sessionId) {
		String pendingKey = String.format(QUIZ_PENDING_KEY_FORMAT, sessionId);
		List<String> questionIds = redisTemplate.opsForList().range(pendingKey, 0, -1);

		if (questionIds == null || questionIds.isEmpty()) {
			return List.of();
		}

		return questionIds.stream()
			.map(UUID::fromString)
			.toList();
	}

	public CachedQuizAnswerDto findAnswer(UUID sessionId, UUID questionId) {
		String answerKey = String.format(QUIZ_ANSWER_KEY_FORMAT, sessionId, questionId);
		Map<Object, Object> entries = redisTemplate.opsForHash().entries(answerKey);

		if (entries.isEmpty()) {
			return null;
		}

		UUID choiceId = UUID.fromString((String)entries.get(FIELD_CHOICE_ID));
		boolean isCorrect = Boolean.parseBoolean((String)entries.get(FIELD_IS_CORRECT));

		return new CachedQuizAnswerDto(questionId, choiceId, isCorrect);
	}

	public List<CachedQuizAnswerDto> findAllAnswers(UUID sessionId) {
		List<UUID> questionIds = getPendingQuestionIds(sessionId);
		List<CachedQuizAnswerDto> answers = new ArrayList<>();

		for (UUID questionId : questionIds) {
			CachedQuizAnswerDto answer = findAnswer(sessionId, questionId);
			if (answer != null) {
				answers.add(answer);
			}
		}

		return answers;
	}

	public void deleteAnswers(UUID sessionId) {
		String pendingKey = String.format(QUIZ_PENDING_KEY_FORMAT, sessionId);
		List<UUID> questionIds = getPendingQuestionIds(sessionId);

		for (UUID questionId : questionIds) {
			String answerKey = String.format(QUIZ_ANSWER_KEY_FORMAT, sessionId, questionId);
			redisTemplate.delete(answerKey);
		}

		redisTemplate.delete(pendingKey);
	}

	public Set<String> findAllQuizKeys(UUID sessionId) {
		String pattern = String.format("wb:session:%s:quiz:*", sessionId);
		Set<String> keys = new HashSet<>();
		try (Cursor<String> cursor = redisTemplate.scan(
			ScanOptions.scanOptions().match(pattern).count(100).build())) {
			cursor.forEachRemaining(keys::add);
		}
		return keys;
	}
}
