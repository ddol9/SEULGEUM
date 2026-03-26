package com.ssafy.fintech.domain.episode.repository;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.episode.dto.response.CachedStoryAnswerDto;
import com.ssafy.fintech.domain.episode.entity.enums.ReportCategory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Repository
@RequiredArgsConstructor
public class StoryAnswerRedisRepository {

	private final RedisTemplate<String, String> redisTemplate;

	private static final long TTL_SECONDS = 7 * 24 * 60 * 60L;

	private static final String FIELD_CHOICE_ID = "choiceId";
	private static final String FIELD_BALANCE_DELTA = "balanceDelta";
	private static final String FIELD_REPORT_CATEGORY = "reportCategory";
	private static final String FIELD_EPISODE_KEY = "episodeKey";
	private static final String FIELD_DESCRIPTION = "description";

	/**
	 * HSETNX로 choiceId 필드를 원자적으로 설정한다.
	 *
	 * @return true = 새로 저장됨 (첫 제출), false = 이미 존재함 (중복 제출)
	 */
	public boolean saveStoryAnswer(
		String answerKey,
		String pendingKey,
		UUID episodeId,
		UUID choiceId,
		int balanceDelta,
		ReportCategory reportCategory,
		String episodeKey,
		String description) {

		boolean saved = Boolean.TRUE.equals(
			redisTemplate.<String, String>opsForHash().putIfAbsent(answerKey, FIELD_CHOICE_ID, choiceId.toString()));

		if (!saved) {
			return false;
		}

		redisTemplate.<String, String>opsForHash().putAll(answerKey, Map.of(
			FIELD_BALANCE_DELTA, String.valueOf(balanceDelta),
			FIELD_REPORT_CATEGORY, reportCategory.name(),
			FIELD_EPISODE_KEY, episodeKey != null ? episodeKey : "",
			FIELD_DESCRIPTION, description != null ? description : ""));
		redisTemplate.expire(answerKey, TTL_SECONDS, TimeUnit.SECONDS);

		redisTemplate.opsForList().rightPush(pendingKey, episodeId.toString());
		redisTemplate.expire(pendingKey, TTL_SECONDS, TimeUnit.SECONDS);

		return true;
	}

	/**
	 * 이미 존재하는 answerKey를 HSET으로 덮어쓴다.
	 * pending 리스트에는 추가하지 않는다 (이미 존재하므로 중복 방지).
	 */
	public void overwriteStoryAnswer(
		String answerKey,
		UUID choiceId,
		int balanceDelta,
		ReportCategory reportCategory,
		String episodeKey,
		String description) {

		redisTemplate.<String, String>opsForHash().putAll(answerKey, Map.of(
			FIELD_CHOICE_ID, choiceId.toString(),
			FIELD_BALANCE_DELTA, String.valueOf(balanceDelta),
			FIELD_REPORT_CATEGORY, reportCategory.name(),
			FIELD_EPISODE_KEY, episodeKey != null ? episodeKey : "",
			FIELD_DESCRIPTION, description != null ? description : ""));
		redisTemplate.expire(answerKey, TTL_SECONDS, TimeUnit.SECONDS);
	}

	public boolean hasAnswer(String answerKey) {
		return Boolean.TRUE.equals(redisTemplate.hasKey(answerKey));
	}

	public List<String> getPendingEpisodeIds(String pendingKey) {
		List<String> result = redisTemplate.opsForList().range(pendingKey, 0, -1);
		return result != null ? result : List.of();
	}

	public Optional<CachedStoryAnswerDto> findAnswer(String answerKey, UUID episodeId) {
		Map<String, String> fields = redisTemplate.<String, String>opsForHash().entries(answerKey);
		if (fields.isEmpty()) {
			return Optional.empty();
		}
		if (fields.get(FIELD_CHOICE_ID) == null || fields.get(FIELD_BALANCE_DELTA) == null
			|| fields.get(FIELD_REPORT_CATEGORY) == null) {
			log.warn("불완전한 Hash 감지, 키 삭제: {}", answerKey);
			redisTemplate.delete(answerKey);
			return Optional.empty();
		}
		return Optional.of(new CachedStoryAnswerDto(
			episodeId,
			UUID.fromString(fields.get(FIELD_CHOICE_ID)),
			Integer.parseInt(fields.get(FIELD_BALANCE_DELTA)),
			ReportCategory.valueOf(fields.get(FIELD_REPORT_CATEGORY)),
			emptyToNull(fields.get(FIELD_EPISODE_KEY)),
			emptyToNull(fields.get(FIELD_DESCRIPTION))));
	}

	public void deleteAnswers(String pendingKey, List<String> answerKeys) {
		Set<String> keys = new HashSet<>(answerKeys);
		keys.add(pendingKey);
		redisTemplate.delete(keys);
	}

	private String emptyToNull(String value) {
		return (value == null || value.isEmpty()) ? null : value;
	}
}
