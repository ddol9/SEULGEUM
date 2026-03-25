package com.ssafy.fintech.domain.quiz.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.episode.entity.Episode;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;
import com.ssafy.fintech.domain.episode.repository.EpisodeRepository;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;
import com.ssafy.fintech.domain.game.entity.enums.Gender;
import com.ssafy.fintech.domain.game.repository.GameSessionRepository;
import com.ssafy.fintech.domain.quiz.dto.request.QuizAnswerRequest;
import com.ssafy.fintech.domain.quiz.dto.response.QuizAnswerResponse;
import com.ssafy.fintech.domain.quiz.entity.QuizChoice;
import com.ssafy.fintech.domain.quiz.entity.QuizQuestion;
import com.ssafy.fintech.domain.quiz.repository.QuizChoiceRepository;
import com.ssafy.fintech.domain.quiz.repository.QuizQuestionRepository;

@ExtendWith(MockitoExtension.class)
class QuizServiceImplTest {

	@Mock
	private GameSessionRepository gameSessionRepository;

	@Mock
	private EpisodeRepository episodeRepository;

	@Mock
	private QuizQuestionRepository quizQuestionRepository;

	@Mock
	private QuizChoiceRepository quizChoiceRepository;

	@Mock
	private QuizCacheService quizCacheService;

	@InjectMocks
	private QuizServiceImpl quizService;

	private UUID memberId;
	private UUID sessionId;
	private UUID episodeId;
	private UUID questionId;
	private UUID choiceId;

	@BeforeEach
	void setUp() {
		memberId = UUID.randomUUID();
		sessionId = UUID.randomUUID();
		episodeId = UUID.randomUUID();
		questionId = UUID.randomUUID();
		choiceId = UUID.randomUUID();
	}

	@Nested
	class 퀴즈_정답_제출 {

		@Test
		void 정답이면_Redis에_저장하고_true를_반환한다() {
			// given
			GameSession session = createSession(memberId, GameSessionStatus.IN_PROGRESS);
			Episode episode = createEpisode(EpisodeType.QUIZ);
			QuizQuestion question = createQuestion(episodeId);
			QuizChoice choice = createChoice(questionId, true);
			QuizAnswerRequest request = new QuizAnswerRequest(questionId, choiceId);

			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));
			given(quizQuestionRepository.findById(questionId)).willReturn(Optional.of(question));
			given(quizChoiceRepository.findById(choiceId)).willReturn(Optional.of(choice));

			// when
			QuizAnswerResponse response = quizService.submitQuizAnswer(memberId, sessionId, episodeId, request);

			// then
			assertThat(response.isCorrect()).isTrue();
			assertThat(response.description()).isEqualTo("테스트 설명");
			then(quizCacheService).should().cacheQuizAnswer(sessionId, questionId, choiceId, true);
		}

		@Test
		void 오답이면_Redis에_저장하고_false를_반환한다() {
			// given
			GameSession session = createSession(memberId, GameSessionStatus.IN_PROGRESS);
			Episode episode = createEpisode(EpisodeType.QUIZ);
			QuizQuestion question = createQuestion(episodeId);
			QuizChoice choice = createChoice(questionId, false);
			QuizAnswerRequest request = new QuizAnswerRequest(questionId, choiceId);

			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));
			given(quizQuestionRepository.findById(questionId)).willReturn(Optional.of(question));
			given(quizChoiceRepository.findById(choiceId)).willReturn(Optional.of(choice));

			// when
			QuizAnswerResponse response = quizService.submitQuizAnswer(memberId, sessionId, episodeId, request);

			// then
			assertThat(response.isCorrect()).isFalse();
			assertThat(response.description()).isEqualTo("테스트 설명");
			then(quizCacheService).should().cacheQuizAnswer(sessionId, questionId, choiceId, false);
		}
	}

	@Nested
	class 퀴즈_정답_제출_예외 {

		@Test
		void 세션이_존재하지_않으면_SESSION_NOT_FOUND_예외가_발생한다() {
			// given
			QuizAnswerRequest request = new QuizAnswerRequest(questionId, choiceId);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.empty());

			// when & then
			assertThatThrownBy(() -> quizService.submitQuizAnswer(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", SESSION_NOT_FOUND);
		}

		@Test
		void 세션_소유자가_아니면_SESSION_ACCESS_DENIED_예외가_발생한다() {
			// given
			UUID otherMemberId = UUID.randomUUID();
			GameSession session = createSession(otherMemberId, GameSessionStatus.IN_PROGRESS);
			QuizAnswerRequest request = new QuizAnswerRequest(questionId, choiceId);

			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));

			// when & then
			assertThatThrownBy(() -> quizService.submitQuizAnswer(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", SESSION_ACCESS_DENIED);
		}

		@Test
		void 세션이_진행중이_아니면_SESSION_NOT_ACTIVE_예외가_발생한다() {
			// given
			GameSession session = createSession(memberId, GameSessionStatus.COMPLETED);
			QuizAnswerRequest request = new QuizAnswerRequest(questionId, choiceId);

			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));

			// when & then
			assertThatThrownBy(() -> quizService.submitQuizAnswer(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", SESSION_NOT_ACTIVE);
		}

		@Test
		void 에피소드가_존재하지_않으면_EPISODE_NOT_FOUND_예외가_발생한다() {
			// given
			GameSession session = createSession(memberId, GameSessionStatus.IN_PROGRESS);
			QuizAnswerRequest request = new QuizAnswerRequest(questionId, choiceId);

			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.empty());

			// when & then
			assertThatThrownBy(() -> quizService.submitQuizAnswer(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", EPISODE_NOT_FOUND);
		}

		@Test
		void 에피소드_타입이_QUIZ가_아니면_EPISODE_TYPE_MISMATCH_예외가_발생한다() {
			// given
			GameSession session = createSession(memberId, GameSessionStatus.IN_PROGRESS);
			Episode episode = createEpisode(EpisodeType.STORY);
			QuizAnswerRequest request = new QuizAnswerRequest(questionId, choiceId);

			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));

			// when & then
			assertThatThrownBy(() -> quizService.submitQuizAnswer(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", EPISODE_TYPE_MISMATCH);
		}

		@Test
		void 문항이_존재하지_않으면_QUESTION_NOT_FOUND_예외가_발생한다() {
			// given
			GameSession session = createSession(memberId, GameSessionStatus.IN_PROGRESS);
			Episode episode = createEpisode(EpisodeType.QUIZ);
			QuizAnswerRequest request = new QuizAnswerRequest(questionId, choiceId);

			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));
			given(quizQuestionRepository.findById(questionId)).willReturn(Optional.empty());

			// when & then
			assertThatThrownBy(() -> quizService.submitQuizAnswer(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", QUESTION_NOT_FOUND);
		}

		@Test
		void 문항이_해당_에피소드_소속이_아니면_QUESTION_NOT_IN_EPISODE_예외가_발생한다() {
			// given
			UUID otherEpisodeId = UUID.randomUUID();
			GameSession session = createSession(memberId, GameSessionStatus.IN_PROGRESS);
			Episode episode = createEpisode(EpisodeType.QUIZ);
			QuizQuestion question = createQuestion(otherEpisodeId);
			QuizAnswerRequest request = new QuizAnswerRequest(questionId, choiceId);

			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));
			given(quizQuestionRepository.findById(questionId)).willReturn(Optional.of(question));

			// when & then
			assertThatThrownBy(() -> quizService.submitQuizAnswer(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", QUESTION_NOT_IN_EPISODE);
		}

		@Test
		void 보기가_존재하지_않으면_CHOICE_NOT_FOUND_예외가_발생한다() {
			// given
			GameSession session = createSession(memberId, GameSessionStatus.IN_PROGRESS);
			Episode episode = createEpisode(EpisodeType.QUIZ);
			QuizQuestion question = createQuestion(episodeId);
			QuizAnswerRequest request = new QuizAnswerRequest(questionId, choiceId);

			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));
			given(quizQuestionRepository.findById(questionId)).willReturn(Optional.of(question));
			given(quizChoiceRepository.findById(choiceId)).willReturn(Optional.empty());

			// when & then
			assertThatThrownBy(() -> quizService.submitQuizAnswer(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", CHOICE_NOT_FOUND);
		}

		@Test
		void 보기가_해당_문항_소속이_아니면_INVALID_CHOICE_FOR_QUESTION_예외가_발생한다() {
			// given
			UUID otherQuestionId = UUID.randomUUID();
			GameSession session = createSession(memberId, GameSessionStatus.IN_PROGRESS);
			Episode episode = createEpisode(EpisodeType.QUIZ);
			QuizQuestion question = createQuestion(episodeId);
			QuizChoice choice = createChoice(otherQuestionId, true);
			QuizAnswerRequest request = new QuizAnswerRequest(questionId, choiceId);

			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));
			given(quizQuestionRepository.findById(questionId)).willReturn(Optional.of(question));
			given(quizChoiceRepository.findById(choiceId)).willReturn(Optional.of(choice));

			// when & then
			assertThatThrownBy(() -> quizService.submitQuizAnswer(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", INVALID_CHOICE_FOR_QUESTION);
		}
	}

	private GameSession createSession(UUID memberId, GameSessionStatus status) {
		GameSession session = GameSession.builder()
			.memberId(memberId)
			.nickname("테스트유저")
			.gender(Gender.MAN)
			.build();

		if (status == GameSessionStatus.COMPLETED) {
			session.complete();
		} else if (status == GameSessionStatus.ABANDONED) {
			session.abandon();
		}

		return session;
	}

	private Episode createEpisode(EpisodeType type) {
		return Episode.builder()
			.episodeKey("test-episode")
			.month(1)
			.week(0)
			.title("테스트 에피소드")
			.episodeType(type)
			.build();
	}

	private QuizQuestion createQuestion(UUID episodeId) {
		return QuizQuestion.builder()
			.episodeId(episodeId)
			.questionNumber(1)
			.questionText("테스트 문항")
			.explanation("테스트 설명")
			.build();
	}

	private QuizChoice createChoice(UUID questionId, boolean isCorrect) {
		return QuizChoice.builder()
			.questionId(questionId)
			.choiceText("테스트 보기")
			.isCorrect(isCorrect)
			.build();
	}
}
