package com.ssafy.fintech.domain.episode.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.episode.dto.request.StoryChoiceRequest;
import com.ssafy.fintech.domain.episode.dto.response.ChoiceResultResponse;
import com.ssafy.fintech.domain.episode.entity.ChoiceResultDialogue;
import com.ssafy.fintech.domain.episode.entity.Episode;
import com.ssafy.fintech.domain.episode.entity.StoryChoiceOption;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;
import com.ssafy.fintech.domain.episode.repository.ChoiceResultDialogueRepository;
import com.ssafy.fintech.domain.episode.repository.EpisodeRepository;
import com.ssafy.fintech.domain.episode.repository.StoryChoiceOptionRepository;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;
import com.ssafy.fintech.domain.game.repository.GameSessionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EpisodeServiceImpl implements EpisodeService {

	private final GameSessionRepository gameSessionRepository;
	private final EpisodeRepository episodeRepository;
	private final StoryChoiceOptionRepository storyChoiceOptionRepository;
	private final ChoiceResultDialogueRepository choiceResultDialogueRepository;
	private final EpisodeCacheService episodeCacheService;

	/**
	 * [Write-Behind] 스토리 선택 처리
	 *
	 * DB 쓰기 횟수: 0회 (기존 구조 대비 3회 감소)
	 * - 기존: INSERT session_story_answers + UPDATE game_sessions.balance + INSERT account_book_entries = 3 DB writes
	 * - 변경: Redis HSET(answer) + Redis INCRBY(balance) = 0 DB writes
	 *
	 * 실제 DB 반영은 세이브 포인트에서 일괄 처리됨.
	 */
	@Override
	public ChoiceResultResponse chooseStory(
		UUID memberId,
		UUID sessionId,
		UUID episodeId,
		StoryChoiceRequest request) {

		// 1. 세션 유효성 검증
		GameSession session = gameSessionRepository.findById(sessionId)
			.orElseThrow(() -> new BusinessException(SESSION_NOT_FOUND));

		if (!session.getMemberId().equals(memberId)) {
			throw new BusinessException(SESSION_ACCESS_DENIED);
		}

		if (session.getStatus() != GameSessionStatus.IN_PROGRESS) {
			throw new BusinessException(SESSION_NOT_ACTIVE);
		}

		// 2. 에피소드 존재 확인 및 타입 검증
		Episode episode = episodeRepository.findById(episodeId)
			.orElseThrow(() -> new BusinessException(EPISODE_NOT_FOUND));

		if (episode.getEpisodeType() != EpisodeType.STORY) {
			throw new BusinessException(INVALID_CHOICE_FOR_EPISODE);
		}

		if (episode.getMonth() != session.getCurrentMonth()
			|| episode.getWeek() != session.getCurrentWeek()) {
			throw new BusinessException(EPISODE_NOT_CURRENT);
		}

		// 3. 중복 선택 방지 (Redis 확인)
		if (episodeCacheService.hasAnswer(sessionId, episodeId)) {
			throw new BusinessException(ALREADY_ANSWERED);
		}

		// 4. 선택지 존재 확인 후 에피소드 소속 검증 (에러 코드 구분)
		StoryChoiceOption choice = storyChoiceOptionRepository
			.findById(request.choiceId())
			.orElseThrow(() -> new BusinessException(CHOICE_NOT_FOUND));

		if (!choice.getEpisodeId().equals(episodeId)) {
			throw new BusinessException(INVALID_CHOICE_FOR_EPISODE);
		}

		// 5. Redis 잔액 초기화 (첫 선택 시 DB 잔액으로 init)
		episodeCacheService.getOrInitBalance(sessionId, session.getBalance());

		// 6. [Write-Behind 핵심] 선택 결과 → Redis에 먼저 캐시 (answer 기록이 선행되어야 잔액 불일치 방지)
		episodeCacheService.cacheStoryAnswer(
			sessionId,
			episodeId,
			choice.getId(),
			choice.getBalanceDelta(),
			choice.getReportCategory(),
			episode.getEpisodeKey(),
			choice.getDescription());

		// 7. [Write-Behind 핵심] 잔액 변경 → Redis에만 반영, DB 쓰기 없음
		int balanceAfter = episodeCacheService.applyBalanceDelta(sessionId, choice.getBalanceDelta());

		log.info("[Write-Behind] 선택 완료 (DB 쓰기 없음) - sessionId={}, episodeId={}, balanceAfter={}",
			sessionId, episodeId, balanceAfter);

		// 8. 결과 대사 조회 (읽기 전용 DB 쿼리)
		List<ChoiceResultDialogue> resultDialogues = choiceResultDialogueRepository
			.findByStoryChoiceOptionIdOrderByOrderIndex(choice.getId());

		return ChoiceResultResponse.of(choice.getBalanceDelta(), balanceAfter, resultDialogues);
	}
}
