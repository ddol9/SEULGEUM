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
import com.ssafy.fintech.domain.episode.entity.ChoiceResultDialogue;
import com.ssafy.fintech.domain.episode.entity.Episode;
import com.ssafy.fintech.domain.episode.entity.StoryChoiceOption;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;
import com.ssafy.fintech.domain.episode.entity.enums.ReportCategory;
import com.ssafy.fintech.domain.episode.entity.enums.SpeakerType;
import com.ssafy.fintech.domain.episode.repository.ChoiceResultDialogueRepository;
import com.ssafy.fintech.domain.episode.repository.EpisodeRepository;
import com.ssafy.fintech.domain.episode.repository.StoryChoiceOptionRepository;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;
import com.ssafy.fintech.domain.game.repository.GameSessionRepository;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("EpisodeServiceImpl - 스토리 선택지 선택")
class EpisodeServiceImplTest {

	@InjectMocks
	EpisodeServiceImpl episodeService;

	@Mock
	GameSessionRepository gameSessionRepository;
	@Mock
	EpisodeRepository episodeRepository;
	@Mock
	StoryChoiceOptionRepository storyChoiceOptionRepository;
	@Mock
	ChoiceResultDialogueRepository choiceResultDialogueRepository;
	@Mock
	EpisodeCacheService episodeCacheService;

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

	@Nested
	@DisplayName("정상 케이스")
	class Success {

		@Test
		@DisplayName("선택 완료 시 balanceDelta·balanceAfter·resultDialogues 반환")
		void chooseStory_success() {
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));
			given(episodeCacheService.hasAnswer(sessionId, episodeId)).willReturn(false);
			given(storyChoiceOptionRepository.findById(choiceId)).willReturn(Optional.of(choice));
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
			given(episodeCacheService.hasAnswer(sessionId, episodeId)).willReturn(false);
			given(storyChoiceOptionRepository.findById(choiceId)).willReturn(Optional.of(choice));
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
			given(episodeCacheService.hasAnswer(sessionId, episodeId)).willReturn(false);
			given(storyChoiceOptionRepository.findById(choiceId)).willReturn(Optional.of(choice));
			given(episodeCacheService.applyBalanceDelta(sessionId, -300_000)).willReturn(200_000);
			given(choiceResultDialogueRepository.findByStoryChoiceOptionIdOrderByOrderIndex(choiceId))
				.willReturn(List.of());

			ChoiceResultResponse response = episodeService.chooseStory(memberId, sessionId, episodeId, request);

			assertThat(response.resultDialogues()).isEmpty();
		}
	}

	@Nested
	@DisplayName("세션 검증 실패")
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
	@DisplayName("에피소드 검증 실패")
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
	@DisplayName("선택지 검증 실패")
	class ChoiceValidation {

		@BeforeEach
		void setUpSessionAndEpisode() {
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(episodeRepository.findById(episodeId)).willReturn(Optional.of(episode));
		}

		@Test
		@DisplayName("이미 선택한 에피소드이면 ALREADY_ANSWERED(409)")
		void alreadyAnswered() {
			given(episodeCacheService.hasAnswer(sessionId, episodeId)).willReturn(true);

			assertThatThrownBy(() -> episodeService.chooseStory(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(ALREADY_ANSWERED);
		}

		@Test
		@DisplayName("존재하지 않는 선택지이면 CHOICE_NOT_FOUND(404)")
		void choiceNotFound() {
			given(episodeCacheService.hasAnswer(sessionId, episodeId)).willReturn(false);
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
			given(episodeCacheService.hasAnswer(sessionId, episodeId)).willReturn(false);
			given(storyChoiceOptionRepository.findById(choiceId)).willReturn(Optional.of(choice));

			assertThatThrownBy(() -> episodeService.chooseStory(memberId, sessionId, episodeId, request))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException)e).getErrorCode())
				.isEqualTo(INVALID_CHOICE_FOR_EPISODE);
		}
	}
}
