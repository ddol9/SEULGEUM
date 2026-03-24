package com.ssafy.fintech.domain.quiz.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.episode.entity.Episode;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;
import com.ssafy.fintech.domain.episode.repository.EpisodeRepository;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;
import com.ssafy.fintech.domain.game.repository.GameSessionRepository;
import com.ssafy.fintech.domain.quiz.dto.request.QuizAnswerRequest;
import com.ssafy.fintech.domain.quiz.dto.response.QuizAnswerResponse;
import com.ssafy.fintech.domain.quiz.entity.QuizChoice;
import com.ssafy.fintech.domain.quiz.entity.QuizQuestion;
import com.ssafy.fintech.domain.quiz.repository.QuizChoiceRepository;
import com.ssafy.fintech.domain.quiz.repository.QuizQuestionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizServiceImpl implements QuizService {

	private final GameSessionRepository gameSessionRepository;
	private final EpisodeRepository episodeRepository;
	private final QuizQuestionRepository quizQuestionRepository;
	private final QuizChoiceRepository quizChoiceRepository;
	private final QuizCacheService quizCacheService;

	@Override
	public QuizAnswerResponse submitQuizAnswer(UUID memberId, UUID sessionId, UUID episodeId,
		QuizAnswerRequest request) {
		// 1. 세션 존재 확인
		GameSession session = gameSessionRepository.findById(sessionId)
			.orElseThrow(() -> new BusinessException(SESSION_NOT_FOUND));

		// 2. 세션 소유자 확인
		if (!session.getMemberId().equals(memberId)) {
			throw new BusinessException(SESSION_ACCESS_DENIED);
		}

		// 3. 세션 IN_PROGRESS 확인
		if (session.getStatus() != GameSessionStatus.IN_PROGRESS) {
			throw new BusinessException(SESSION_NOT_ACTIVE);
		}

		// 4. 에피소드 존재 + EpisodeType.QUIZ 확인
		Episode episode = episodeRepository.findById(episodeId)
			.orElseThrow(() -> new BusinessException(EPISODE_NOT_FOUND));

		if (episode.getEpisodeType() != EpisodeType.QUIZ) {
			throw new BusinessException(EPISODE_TYPE_MISMATCH);
		}

		// 5. 에피소드가 현재 세션 진행 위치인지 확인
		if (episode.getMonth() != session.getCurrentMonth()
			|| episode.getWeek() != session.getCurrentWeek()) {
			throw new BusinessException(EPISODE_NOT_CURRENT);
		}

		// 6. 문항(QuizQuestion) 존재 확인
		QuizQuestion question = quizQuestionRepository.findById(request.questionId())
			.orElseThrow(() -> new BusinessException(QUESTION_NOT_FOUND));

		// 7. 문항이 해당 에피소드 소속인지
		if (!question.getEpisodeId().equals(episodeId)) {
			throw new BusinessException(QUESTION_NOT_IN_EPISODE);
		}

		// 8. 보기(QuizChoice) 존재 확인
		QuizChoice choice = quizChoiceRepository.findById(request.choiceId())
			.orElseThrow(() -> new BusinessException(CHOICE_NOT_FOUND));

		// 9. 보기가 해당 문항 소속인지
		if (!choice.getQuestionId().equals(request.questionId())) {
			throw new BusinessException(INVALID_CHOICE_FOR_QUESTION);
		}

		// 10. 첫 제출이면 Redis 저장 (재시도 시 캐시 스킵, 정답 여부만 반환)
		quizCacheService.cacheQuizAnswer(sessionId, request.questionId(), request.choiceId(), choice.isCorrect());

		// 11. choice.isCorrect() 및 explanation 반환
		return new QuizAnswerResponse(choice.isCorrect(), question.getExplanation());
	}
}
