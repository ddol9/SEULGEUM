package com.ssafy.fintech.domain.episode.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.episode.dto.request.StoryChoiceRequest;
import com.ssafy.fintech.domain.episode.dto.response.ChoiceResultResponse;
import com.ssafy.fintech.domain.episode.dto.response.EpisodeResponse;
import com.ssafy.fintech.domain.episode.dto.response.PrologueEpisodeResult;
import com.ssafy.fintech.domain.episode.dto.response.QuizEpisodeResult;
import com.ssafy.fintech.domain.episode.dto.response.SeminarEpisodeResult;
import com.ssafy.fintech.domain.episode.dto.response.StoryEpisodeResult;
import com.ssafy.fintech.domain.episode.entity.ChoiceResultDialogue;
import com.ssafy.fintech.domain.episode.entity.Dialogue;
import com.ssafy.fintech.domain.episode.entity.Episode;
import com.ssafy.fintech.domain.episode.entity.EpisodeAsset;
import com.ssafy.fintech.domain.episode.entity.Seminar;
import com.ssafy.fintech.domain.episode.entity.SeminarSection;
import com.ssafy.fintech.domain.episode.entity.SeminarSlideItem;
import com.ssafy.fintech.domain.episode.entity.SeminarSlidePoint;
import com.ssafy.fintech.domain.episode.entity.StoryChoiceOption;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;
import com.ssafy.fintech.domain.episode.entity.enums.ReportCategory;
import com.ssafy.fintech.domain.episode.entity.enums.SpeakerType;
import com.ssafy.fintech.domain.episode.repository.ChoiceResultDialogueRepository;
import com.ssafy.fintech.domain.episode.repository.DialogueRepository;
import com.ssafy.fintech.domain.episode.repository.EpisodeAssetRepository;
import com.ssafy.fintech.domain.episode.repository.EpisodeRepository;
import com.ssafy.fintech.domain.episode.repository.SeminarRepository;
import com.ssafy.fintech.domain.episode.repository.StoryChoiceOptionRepository;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;
import com.ssafy.fintech.domain.game.repository.GameSessionRepository;
import com.ssafy.fintech.domain.quiz.entity.QuizChoice;
import com.ssafy.fintech.domain.quiz.entity.QuizQuestion;
import com.ssafy.fintech.domain.quiz.repository.QuizChoiceRepository;
import com.ssafy.fintech.domain.quiz.repository.QuizQuestionRepository;
import com.ssafy.fintech.domain.quiz.service.QuizCacheService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("EpisodeServiceImpl")
class EpisodeServiceImplTest {

	@InjectMocks
	EpisodeServiceImpl episodeService;

	@Mock
	GameSessionRepository gameSessionRepository;
	@Mock
	EpisodeRepository episodeRepository;
	@Mock
	EpisodeAssetRepository episodeAssetRepository;
	@Mock
	DialogueRepository dialogueRepository;
	@Mock
	StoryChoiceOptionRepository storyChoiceOptionRepository;
	@Mock
	SeminarRepository seminarRepository;
	@Mock
	QuizQuestionRepository quizQuestionRepository;
	@Mock
	QuizChoiceRepository quizChoiceRepository;
	@Mock
	ChoiceResultDialogueRepository choiceResultDialogueRepository;
	@Mock
	EpisodeCacheService episodeCacheService;
	@Mock
	QuizCacheService quizCacheService;

	UUID memberId;
	UUID sessionId;
	UUID episodeId;
	UUID choiceId;

	GameSession session;
	Episode episode;
	StoryChoiceOption choice;
	ChoiceResultDialogue dialogue;
	StoryChoiceRequest request;

	@BeforeEach
	void setUp() {
		memberId = UUID.randomUUID();
		sessionId = UUID.randomUUID();
		episodeId = UUID.randomUUID();
		choiceId = UUID.randomUUID();

		session = mock(GameSession.class);
		given(session.getMemberId()).willReturn(memberId);
		given(session.getStatus()).willReturn(GameSessionStatus.IN_PROGRESS);
		given(session.getBalance()).willReturn(500_000);

		episode = mock(Episode.class);
		given(episode.getId()).willReturn(episodeId);
		given(episode.getTitle()).willReturn("테스트 에피소드");
		given(episode.getEpisodeType()).willReturn(EpisodeType.STORY);
		given(episode.getEpisodeKey()).willReturn("ep_1_1");

		choice = mock(StoryChoiceOption.class);
		given(choice.getId()).willReturn(choiceId);
		given(choice.getEpisodeId()).willReturn(episodeId);
		given(choice.getBalanceDelta()).willReturn(-300_000);
		given(choice.getReportCategory()).willReturn(ReportCategory.IMPULSE);
		given(choice.getDescription()).willReturn("스마트워치를 샀다.");

		dialogue = mock(ChoiceResultDialogue.class);
		given(dialogue.getOrderIndex()).willReturn(1);
		given(dialogue.getSpeaker()).willReturn(SpeakerType.ME);
		given(dialogue.getTalk()).willReturn("결국 스마트워치를 샀다. 30만원이 사라졌어.");
		given(dialogue.getCharacterKey()).willReturn("me_default");
		given(dialogue.getEmotion()).willReturn("sad");
		given(dialogue.getSfxKey()).willReturn("sfx_money_out");

		request = new StoryChoiceRequest(choiceId);
	}

	// ────────────────────────────────────────────────────────────
	// getEpisode
	// ────────────────────────────────────────────────────────────

	@Nested
	@DisplayName("getEpisode - 정상 케이스")
	class GetEpisodeSuccess {

		@BeforeEach
		void setUpSession() {
			given(session.getCurrentMonth()).willReturn(1);
			given(session.getCurrentWeek()).willReturn(1);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
		}

		@Test
		@DisplayName("STORY 타입 - StoryEpisodeResult 반환")
		void getEpisode_story() {
			UUID assetId = UUID.randomUUID();
			EpisodeAsset asset = mock(EpisodeAsset.class);
			given(asset.getId()).willReturn(assetId);
			given(asset.getSceneOrder()).willReturn(1);
			given(asset.getBackgroundKey()).willReturn("home_morning");
			given(asset.getBgmKey()).willReturn("bgm_home");

			Dialogue dl = mock(Dialogue.class);
			given(dl.getEpisodeAssetId()).willReturn(assetId);
			given(dl.getOrderIndex()).willReturn(1);
			given(dl.getSpeaker()).willReturn(SpeakerType.ME);
			given(dl.getTalk()).willReturn("출근하다가 광고를 봤어.");
			given(dl.getCharacterKey()).willReturn(null);
			given(dl.getEmotion()).willReturn(null);
			given(dl.getSfxKey()).willReturn(null);

			StoryChoiceOption optionA = mock(StoryChoiceOption.class);
			given(optionA.getId()).willReturn(UUID.randomUUID());
			given(optionA.getDisplayCost()).willReturn("30만원 소비");
			given(optionA.getDescription()).willReturn("지금 바로 구매한다.");

			given(episode.getEpisodeType()).willReturn(EpisodeType.STORY);
			given(episodeRepository.findByMonthAndWeek(1, 1)).willReturn(List.of(episode));
			given(episodeAssetRepository.findByEpisodeId(episodeId)).willReturn(List.of(asset));
			given(dialogueRepository.findByEpisodeAssetIdInOrderByOrderIndex(List.of(assetId))).willReturn(List.of(dl));
			given(storyChoiceOptionRepository.findByEpisodeId(episodeId)).willReturn(List.of(optionA));

			EpisodeResponse response = episodeService.getEpisode(memberId, sessionId, 1, 1);

			assertThat(response.type()).isEqualTo(EpisodeType.STORY);
			StoryEpisodeResult result = (StoryEpisodeResult)response.result();
			assertThat(result.episodeId()).isEqualTo(episodeId);
			assertThat(result.scenes()).hasSize(1);
			assertThat(result.scenes().get(0).sceneOrder()).isEqualTo(1);
			assertThat(result.scenes().get(0).dialogues()).hasSize(1);
			assertThat(result.choices()).hasSize(1);
		}

		@Test
		@DisplayName("QUIZ 타입 - clearSession 호출 후 QuizEpisodeResult 반환")
		void getEpisode_quiz() {
			UUID questionId = UUID.randomUUID();
			QuizQuestion question = mock(QuizQuestion.class);
			given(question.getId()).willReturn(questionId);
			given(question.getQuestionNumber()).willReturn(1);
			given(question.getQuestionText()).willReturn("스미싱이란?");
			given(question.getExplanation()).willReturn("SMS + 피싱의 합성어");

			QuizChoice quizChoice = mock(QuizChoice.class);
			given(quizChoice.getId()).willReturn(UUID.randomUUID());
			given(quizChoice.getQuestionId()).willReturn(questionId);
			given(quizChoice.getChoiceText()).willReturn("링크를 클릭한다.");

			given(episode.getEpisodeType()).willReturn(EpisodeType.QUIZ);
			given(episodeRepository.findByMonthAndWeek(1, 0)).willReturn(List.of(episode));
			given(quizQuestionRepository.findByEpisodeId(episodeId)).willReturn(List.of(question));
			given(quizChoiceRepository.findByQuestionIdIn(List.of(questionId))).willReturn(List.of(quizChoice));
			given(session.getCurrentWeek()).willReturn(0);

			EpisodeResponse response = episodeService.getEpisode(memberId, sessionId, 1, 0);

			then(quizCacheService).should().clearSession(sessionId);
			assertThat(response.type()).isEqualTo(EpisodeType.QUIZ);
			QuizEpisodeResult result = (QuizEpisodeResult)response.result();
			assertThat(result.questions()).hasSize(1);
			assertThat(result.questions().get(0).questionText()).isEqualTo("스미싱이란?");
			assertThat(result.questions().get(0).choices()).hasSize(1);
		}

		@Test
		@DisplayName("PROLOGUE 타입 - {nickname} 치환된 PrologueEpisodeResult 반환")
		void getEpisode_prologue() {
			UUID assetId = UUID.randomUUID();
			EpisodeAsset asset = mock(EpisodeAsset.class);
			given(asset.getId()).willReturn(assetId);
			given(asset.getSceneOrder()).willReturn(1);
			given(asset.getBackgroundKey()).willReturn("office_day");
			given(asset.getBgmKey()).willReturn("bgm_intro");

			Dialogue dl = mock(Dialogue.class);
			given(dl.getEpisodeAssetId()).willReturn(assetId);
			given(dl.getOrderIndex()).willReturn(1);
			given(dl.getSpeaker()).willReturn(SpeakerType.ME);
			given(dl.getTalk()).willReturn("안녕하세요, 저는 {nickname}예요.");
			given(dl.getCharacterKey()).willReturn("me_default");
			given(dl.getEmotion()).willReturn("neutral");
			given(dl.getSfxKey()).willReturn(null);

			given(episode.getEpisodeType()).willReturn(EpisodeType.PROLOGUE);
			given(episodeRepository.findByMonthAndWeek(1, 0)).willReturn(List.of(episode));
			given(episodeAssetRepository.findByEpisodeId(episodeId)).willReturn(List.of(asset));
			given(dialogueRepository.findByEpisodeAssetIdInOrderByOrderIndex(List.of(assetId))).willReturn(List.of(dl));
			given(session.getCurrentWeek()).willReturn(0);
			given(session.getNickname()).willReturn("김싸피");

			EpisodeResponse response = episodeService.getEpisode(memberId, sessionId, 1, 0);

			assertThat(response.type()).isEqualTo(EpisodeType.PROLOGUE);
			PrologueEpisodeResult result = (PrologueEpisodeResult)response.result();
			assertThat(result.episodeId()).isEqualTo(episodeId);
			assertThat(result.scenes()).hasSize(1);
			assertThat(result.scenes().get(0).dialogues().get(0).talk())
				.isEqualTo("안녕하세요, 저는 김싸피예요.");
		}

		@Test
		@DisplayName("SEMINAR 타입 - SeminarEpisodeResult 반환")
		void getEpisode_seminar() {
			SeminarSlideItem slideItem = mock(SeminarSlideItem.class);
			given(slideItem.getId()).willReturn(UUID.randomUUID());
			given(slideItem.getDisplayOrder()).willReturn(1);
			given(slideItem.getContent()).willReturn("스미싱 문자 예시");

			SeminarSlidePoint slidePoint = mock(SeminarSlidePoint.class);
			given(slidePoint.getId()).willReturn(UUID.randomUUID());
			given(slidePoint.getDisplayOrder()).willReturn(1);
			given(slidePoint.getHeader()).willReturn("스미싱 개요");
			given(slidePoint.getDescription()).willReturn("스미싱 문자는...");
			given(slidePoint.getSlideItems()).willReturn(List.of(slideItem));

			SeminarSection section = mock(SeminarSection.class);
			given(section.getId()).willReturn(UUID.randomUUID());
			given(section.getDisplayOrder()).willReturn(1);
			given(section.getTitle()).willReturn("스미싱의 정의");
			given(section.getSlidePoints()).willReturn(List.of(slidePoint));

			Seminar seminar = mock(Seminar.class);
			given(seminar.getEpisodeId()).willReturn(episodeId);
			given(seminar.getSeminarTitle()).willReturn("스미싱이란?");
			given(seminar.getSummary()).willReturn("요약");
			given(seminar.getSections()).willReturn(List.of(section));

			given(episode.getEpisodeType()).willReturn(EpisodeType.SEMINAR);
			given(episodeRepository.findByMonthAndWeek(1, 4)).willReturn(List.of(episode));
			given(seminarRepository.findByEpisodeId(episodeId)).willReturn(Optional.of(seminar));
			given(session.getCurrentWeek()).willReturn(4);

			EpisodeResponse response = episodeService.getEpisode(memberId, sessionId, 1, 4);

			assertThat(response.type()).isEqualTo(EpisodeType.SEMINAR);
			SeminarEpisodeResult result = (SeminarEpisodeResult)response.result();
			assertThat(result.episodeId()).isEqualTo(episodeId);
			assertThat(result.seminarTitle()).isEqualTo("스미싱이란?");
			assertThat(result.summary()).isEqualTo("요약");
			assertThat(result.sections()).hasSize(1);
			assertThat(result.sections().get(0).title()).isEqualTo("스미싱의 정의");
			assertThat(result.sections().get(0).slidePoints()).hasSize(1);
			assertThat(result.sections().get(0).slidePoints().get(0).slideItems()).hasSize(1);
		}

		@Test
		@DisplayName("SEMINAR 타입 - 세미나가 없으면 EPISODE_NOT_FOUND")
		void getEpisode_seminarNotFound() {
			given(episode.getEpisodeType()).willReturn(EpisodeType.SEMINAR);
			given(episodeRepository.findByMonthAndWeek(1, 4)).willReturn(List.of(episode));
			given(seminarRepository.findByEpisodeId(episodeId)).willReturn(Optional.empty());
			given(session.getCurrentWeek()).willReturn(4);

			assertThatThrownBy(() -> episodeService.getEpisode(memberId, sessionId, 1, 4))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(EPISODE_NOT_FOUND);
		}
	}

	@Nested
	@DisplayName("getEpisode - 세션 검증 실패")
	class GetEpisodeSessionValidation {

		@Test
		@DisplayName("세션이 없으면 SESSION_NOT_FOUND")
		void sessionNotFound() {
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.empty());

			assertThatThrownBy(() -> episodeService.getEpisode(memberId, sessionId, 1, 1))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(SESSION_NOT_FOUND);
		}

		@Test
		@DisplayName("세션 소유자가 다르면 SESSION_ACCESS_DENIED")
		void sessionAccessDenied() {
			given(session.getMemberId()).willReturn(UUID.randomUUID());
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));

			assertThatThrownBy(() -> episodeService.getEpisode(memberId, sessionId, 1, 1))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(SESSION_ACCESS_DENIED);
		}

		@Test
		@DisplayName("완료된 세션이면 SESSION_NOT_ACTIVE")
		void sessionCompleted() {
			given(session.getStatus()).willReturn(GameSessionStatus.COMPLETED);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));

			assertThatThrownBy(() -> episodeService.getEpisode(memberId, sessionId, 1, 1))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(SESSION_NOT_ACTIVE);
		}
	}

	@Nested
	@DisplayName("getEpisode - 진행 위치 검증 실패")
	class GetEpisodeProgressValidation {

		@BeforeEach
		void setUpSession() {
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(session.getCurrentMonth()).willReturn(2);
			given(session.getCurrentWeek()).willReturn(3);
		}

		@Test
		@DisplayName("요청 month가 세션 현재 위치와 다르면 INVALID_EPISODE_PROGRESS")
		void monthMismatch() {
			assertThatThrownBy(() -> episodeService.getEpisode(memberId, sessionId, 1, 3))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(INVALID_EPISODE_PROGRESS);
		}

		@Test
		@DisplayName("요청 week가 세션 현재 위치와 다르면 INVALID_EPISODE_PROGRESS")
		void weekMismatch() {
			assertThatThrownBy(() -> episodeService.getEpisode(memberId, sessionId, 2, 1))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(INVALID_EPISODE_PROGRESS);
		}
	}

	@Nested
	@DisplayName("getEpisode - 에피소드 조회 실패")
	class GetEpisodeNotFound {

		@Test
		@DisplayName("해당 month/week 에피소드가 없으면 EPISODE_NOT_FOUND")
		void episodeNotFound() {
			given(session.getCurrentMonth()).willReturn(1);
			given(session.getCurrentWeek()).willReturn(1);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findByMonthAndWeek(1, 1)).willReturn(List.of());

			assertThatThrownBy(() -> episodeService.getEpisode(memberId, sessionId, 1, 1))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(EPISODE_NOT_FOUND);
		}
	}

	// ────────────────────────────────────────────────────────────
	// chooseStory
	// ────────────────────────────────────────────────────────────

	@Nested
	@DisplayName("chooseStory - 정상 케이스")
	class Success {

		@Test
		@DisplayName("선택 완료 시 balanceDelta·balanceAfter·resultDialogues 반환")
		void chooseStory_success() {
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));
			given(storyChoiceOptionRepository.findById(choiceId)).willReturn(Optional.of(choice));
			given(episodeCacheService.cacheStoryAnswer(any(), any(), any(), anyInt(), any(), any(), any()))
				.willReturn(true);
			given(episodeCacheService.applyBalanceDelta(sessionId, -300_000)).willReturn(200_000);
			given(choiceResultDialogueRepository.findByStoryChoiceOptionIdOrderByOrderIndex(choiceId))
				.willReturn(List.of(dialogue));

			ChoiceResultResponse response = episodeService.chooseStory(memberId, sessionId, episodeId, request);

			assertThat(response.balanceDelta()).isEqualTo(-300_000);
			assertThat(response.balanceAfter()).isEqualTo(200_000);
			assertThat(response.resultDialogues()).hasSize(1);
			assertThat(response.resultDialogues().get(0).talk())
				.isEqualTo("결국 스마트워치를 샀다. 30만원이 사라졌어.");
		}

		@Test
		@DisplayName("선택 시 getOrInitBalance → cacheStoryAnswer → applyBalanceDelta 순서 보장")
		void chooseStory_writeBehindOrder() {
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));
			given(storyChoiceOptionRepository.findById(choiceId)).willReturn(Optional.of(choice));
			given(episodeCacheService.cacheStoryAnswer(any(), any(), any(), anyInt(), any(), any(), any()))
				.willReturn(true);
			given(episodeCacheService.applyBalanceDelta(sessionId, -300_000)).willReturn(200_000);
			given(choiceResultDialogueRepository.findByStoryChoiceOptionIdOrderByOrderIndex(choiceId))
				.willReturn(List.of());

			var inOrder = inOrder(episodeCacheService);

			episodeService.chooseStory(memberId, sessionId, episodeId, request);

			inOrder.verify(episodeCacheService).getOrInitBalance(sessionId, 500_000);
			inOrder.verify(episodeCacheService).cacheStoryAnswer(eq(sessionId), eq(episodeId), eq(choiceId),
				eq(-300_000), eq(ReportCategory.IMPULSE), eq("ep_1_1"), eq("스마트워치를 샀다."));
			inOrder.verify(episodeCacheService).applyBalanceDelta(sessionId, -300_000);
		}

		@Test
		@DisplayName("결과 대사가 없어도 빈 리스트로 정상 반환")
		void chooseStory_noResultDialogues() {
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));
			given(storyChoiceOptionRepository.findById(choiceId)).willReturn(Optional.of(choice));
			given(episodeCacheService.cacheStoryAnswer(any(), any(), any(), anyInt(), any(), any(), any()))
				.willReturn(true);
			given(episodeCacheService.applyBalanceDelta(sessionId, -300_000)).willReturn(200_000);
			given(choiceResultDialogueRepository.findByStoryChoiceOptionIdOrderByOrderIndex(choiceId))
				.willReturn(List.of());

			ChoiceResultResponse response = episodeService.chooseStory(memberId, sessionId, episodeId, request);

			assertThat(response.resultDialogues()).isEmpty();
		}
	}

	@Nested
	@DisplayName("chooseStory - 세션 검증 실패")
	class SessionValidation {

		@Test
		@DisplayName("세션이 없으면 SESSION_NOT_FOUND(404)")
		void sessionNotFound() {
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.empty());

			assertThatThrownBy(() -> episodeService.chooseStory(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(SESSION_NOT_FOUND);
		}

		@Test
		@DisplayName("세션 소유자가 다르면 SESSION_ACCESS_DENIED(403)")
		void sessionAccessDenied() {
			given(session.getMemberId()).willReturn(UUID.randomUUID());
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));

			assertThatThrownBy(() -> episodeService.chooseStory(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(SESSION_ACCESS_DENIED);
		}

		@Test
		@DisplayName("완료된 세션이면 SESSION_NOT_ACTIVE(409)")
		void sessionCompleted() {
			given(session.getStatus()).willReturn(GameSessionStatus.COMPLETED);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));

			assertThatThrownBy(() -> episodeService.chooseStory(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(SESSION_NOT_ACTIVE);
		}

		@Test
		@DisplayName("포기한 세션이면 SESSION_NOT_ACTIVE(409)")
		void sessionAbandoned() {
			given(session.getStatus()).willReturn(GameSessionStatus.ABANDONED);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));

			assertThatThrownBy(() -> episodeService.chooseStory(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(SESSION_NOT_ACTIVE);
		}
	}

	@Nested
	@DisplayName("chooseStory - 에피소드 검증 실패")
	class EpisodeValidation {

		@BeforeEach
		void setUpSession() {
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
		}

		@Test
		@DisplayName("에피소드가 없으면 EPISODE_NOT_FOUND(404)")
		void episodeNotFound() {
			given(episodeRepository.findById(episodeId)).willReturn(Optional.empty());

			assertThatThrownBy(() -> episodeService.chooseStory(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(EPISODE_NOT_FOUND);
		}

		@Test
		@DisplayName("QUIZ 타입 에피소드이면 INVALID_CHOICE_FOR_EPISODE(400)")
		void quizTypeEpisode() {
			given(episode.getEpisodeType()).willReturn(EpisodeType.QUIZ);
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));

			assertThatThrownBy(() -> episodeService.chooseStory(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(INVALID_CHOICE_FOR_EPISODE);
		}

		@Test
		@DisplayName("SEMINAR 타입 에피소드이면 INVALID_CHOICE_FOR_EPISODE(400)")
		void seminarTypeEpisode() {
			given(episode.getEpisodeType()).willReturn(EpisodeType.SEMINAR);
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));

			assertThatThrownBy(() -> episodeService.chooseStory(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(INVALID_CHOICE_FOR_EPISODE);
		}
	}

	@Nested
	@DisplayName("chooseStory - 선택지 검증 실패")
	class ChoiceValidation {

		@BeforeEach
		void setUpSessionAndEpisode() {
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));
		}

		@Test
		@DisplayName("이미 선택한 에피소드이면 ALREADY_ANSWERED(409)")
		void alreadyAnswered() {
			given(storyChoiceOptionRepository.findById(choiceId)).willReturn(Optional.of(choice));
			given(episodeCacheService.cacheStoryAnswer(any(), any(), any(), anyInt(), any(), any(), any()))
				.willReturn(false);

			assertThatThrownBy(() -> episodeService.chooseStory(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(ALREADY_ANSWERED);
		}

		@Test
		@DisplayName("존재하지 않는 선택지이면 CHOICE_NOT_FOUND(404)")
		void choiceNotFound() {
			given(storyChoiceOptionRepository.findById(choiceId)).willReturn(Optional.empty());

			assertThatThrownBy(() -> episodeService.chooseStory(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(CHOICE_NOT_FOUND);
		}

		@Test
		@DisplayName("선택지가 해당 에피소드 소속이 아니면 INVALID_CHOICE_FOR_EPISODE(400)")
		void choiceNotBelongToEpisode() {
			given(choice.getEpisodeId()).willReturn(UUID.randomUUID());
			given(storyChoiceOptionRepository.findById(choiceId)).willReturn(Optional.of(choice));

			assertThatThrownBy(() -> episodeService.chooseStory(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(INVALID_CHOICE_FOR_EPISODE);
		}
	}
}
