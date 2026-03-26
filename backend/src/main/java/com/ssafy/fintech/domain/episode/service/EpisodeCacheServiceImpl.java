package com.ssafy.fintech.domain.episode.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.ssafy.fintech.domain.episode.dto.response.CachedStoryAnswerDto;
import com.ssafy.fintech.domain.episode.entity.enums.ReportCategory;
import com.ssafy.fintech.domain.episode.repository.SessionBalanceRedisRepository;
import com.ssafy.fintech.domain.episode.repository.StoryAnswerRedisRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class EpisodeCacheServiceImpl implements EpisodeCacheService {

	private final StoryAnswerRedisRepository storyAnswerRedisRepository;
	private final SessionBalanceRedisRepository gameSessionRedisRepository;

	private static final String KEY_BALANCE = "wb:session:%s:balance";
	private static final String KEY_ANSWER = "wb:session:%s:answer:%s";
	private static final String KEY_PENDING = "wb:session:%s:pending";

	@Override
	public boolean cacheStoryAnswer(
		UUID sessionId,
		UUID episodeId,
		UUID choiceId,
		int balanceDelta,
		ReportCategory reportCategory,
		String episodeKey,
		String description) {

		boolean saved = storyAnswerRedisRepository.saveStoryAnswer(
			answerKey(sessionId, episodeId),
			pendingKey(sessionId),
			episodeId, choiceId, balanceDelta, reportCategory, episodeKey, description);
		if (saved) {
			log.debug("[Write-Behind] 선택 캐시 저장 - sessionId={}, episodeId={}, balanceDelta={}",
				sessionId, episodeId, balanceDelta);
		}
		return saved;
	}

	@Override
	public int getOrInitBalance(UUID sessionId, int fallbackBalance) {
		String balanceKey = balanceKey(sessionId);
		boolean initialized = gameSessionRedisRepository.initBalanceIfAbsent(balanceKey, fallbackBalance);
		if (initialized) {
			log.debug("[Write-Behind] 잔액 초기화 - sessionId={}, balance={}", sessionId, fallbackBalance);
			return fallbackBalance;
		}
		String cached = gameSessionRedisRepository.getBalance(balanceKey);
		return cached != null ? Integer.parseInt(cached) : fallbackBalance;
	}

	@Override
	public int applyBalanceDelta(UUID sessionId, int delta) {
		long newBalance = gameSessionRedisRepository.incrementBalance(balanceKey(sessionId), delta);
		log.debug("[Write-Behind] 잔액 변경 - sessionId={}, delta={}, newBalance={}", sessionId, delta, newBalance);
		return (int)newBalance;
	}

	@Override
	public boolean hasAnswer(UUID sessionId, UUID episodeId) {
		return storyAnswerRedisRepository.hasAnswer(answerKey(sessionId, episodeId));
	}

	@Override
	public Optional<CachedStoryAnswerDto> findAnswer(UUID sessionId, UUID episodeId) {
		return storyAnswerRedisRepository.findAnswer(answerKey(sessionId, episodeId), episodeId);
	}

	@Override
	public void overwriteCachedStoryAnswer(
		UUID sessionId,
		UUID episodeId,
		UUID choiceId,
		int balanceDelta,
		ReportCategory reportCategory,
		String episodeKey,
		String description) {

		storyAnswerRedisRepository.overwriteStoryAnswer(
			answerKey(sessionId, episodeId), choiceId, balanceDelta, reportCategory, episodeKey, description);
		log.debug("[Write-Behind] 선택 캐시 덮어쓰기 - sessionId={}, episodeId={}, balanceDelta={}",
			sessionId, episodeId, balanceDelta);
	}

	@Override
	public List<CachedStoryAnswerDto> getAnswers(UUID sessionId) {
		List<String> episodeIdStrings = storyAnswerRedisRepository.getPendingEpisodeIds(pendingKey(sessionId));
		if (episodeIdStrings.isEmpty()) {
			return List.of();
		}

		List<CachedStoryAnswerDto> answers = new ArrayList<>();
		for (String episodeIdStr : episodeIdStrings) {
			UUID episodeId = UUID.fromString(episodeIdStr);
			storyAnswerRedisRepository.findAnswer(answerKey(sessionId, episodeId), episodeId)
				.ifPresentOrElse(
					answers::add,
					() -> log.warn("[Write-Behind] answer 캐시 누락 - sessionId={}, episodeId={}", sessionId, episodeId));
		}
		return answers;
	}

	@Override
	public void clearSession(UUID sessionId) {
		List<String> episodeIds = storyAnswerRedisRepository.getPendingEpisodeIds(pendingKey(sessionId));
		List<String> answerKeys = episodeIds.stream()
			.map(id -> answerKey(sessionId, UUID.fromString(id)))
			.toList();

		storyAnswerRedisRepository.deleteAnswers(pendingKey(sessionId), answerKeys);
		gameSessionRedisRepository.deleteBalance(balanceKey(sessionId));
		log.info("[Write-Behind] 세션 캐시 전체 삭제 - sessionId={}, deletedAnswers={}", sessionId, answerKeys.size());
	}

	// ────────────────────────── Key helpers ──────────────────────────

	private String balanceKey(UUID sessionId) {
		return String.format(KEY_BALANCE, sessionId);
	}

	private String answerKey(UUID sessionId, UUID episodeId) {
		return String.format(KEY_ANSWER, sessionId, episodeId);
	}

	private String pendingKey(UUID sessionId) {
		return String.format(KEY_PENDING, sessionId);
	}
}
