package com.ssafy.fintech.domain.game.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.episode.dto.response.PrologueEpisodeResult;
import com.ssafy.fintech.domain.episode.entity.Dialogue;
import com.ssafy.fintech.domain.episode.entity.Episode;
import com.ssafy.fintech.domain.episode.entity.EpisodeAsset;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;
import com.ssafy.fintech.domain.episode.entity.enums.SpeakerType;
import com.ssafy.fintech.domain.episode.repository.DialogueRepository;
import com.ssafy.fintech.domain.episode.repository.EpisodeAssetRepository;
import com.ssafy.fintech.domain.episode.repository.EpisodeRepository;
import com.ssafy.fintech.domain.game.dto.request.CreateSessionRequest;
import com.ssafy.fintech.domain.game.dto.response.CreateSessionResponse;
import com.ssafy.fintech.domain.game.dto.response.SessionSummaryResponse;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;
import com.ssafy.fintech.domain.game.entity.enums.Gender;
import com.ssafy.fintech.domain.game.repository.GameSessionRepository;
import com.ssafy.fintech.domain.member.entity.Member;
import com.ssafy.fintech.domain.member.entity.enums.Provider;
import com.ssafy.fintech.domain.member.repository.MemberRepository;

@ExtendWith(MockitoExtension.class)
class GameServiceImplTest {

	@Mock
	private GameSessionRepository gameSessionRepository;

	@Mock
	private MemberRepository memberRepository;

	@Mock
	private EpisodeRepository episodeRepository;

	@Mock
	private EpisodeAssetRepository episodeAssetRepository;

	@Mock
	private DialogueRepository dialogueRepository;

	@InjectMocks
	private GameServiceImpl gameService;

	@Test
	void 진행중인_세션이_없으면_빈_세션정보를_반환한다() {
		// given
		UUID memberId = UUID.randomUUID();
		given(gameSessionRepository.findInProgressByMemberId(memberId)).willReturn(Optional.empty());

		// when
		SessionSummaryResponse response = gameService.getSessionSummary(memberId);

		// then
		assertThat(response.hasActiveSession()).isFalse();
		assertThat(response.session()).isNull();
	}

	@Test
	void 진행중인_세션이_있으면_세션정보와_다음진행위치를_반환한다() {
		// given
		UUID memberId = UUID.randomUUID();
		GameSession gameSession = GameSession.builder()
			.memberId(memberId)
			.nickname("희망이")
			.gender(Gender.WOMAN)
			.build();
		gameSession.advanceTo(3, 2);
		given(gameSessionRepository.findInProgressByMemberId(memberId)).willReturn(Optional.of(gameSession));

		// when
		SessionSummaryResponse response = gameService.getSessionSummary(memberId);

		// then
		assertThat(response.hasActiveSession()).isTrue();
		assertThat(response.session()).isNotNull();
		assertThat(response.session().currentMonth()).isEqualTo(3);
		assertThat(response.session().currentWeek()).isEqualTo(2);
		assertThat(response.session().nextMonth()).isEqualTo(3);
		assertThat(response.session().nextWeek()).isEqualTo(3);
	}

	@Test
	void 사주차_세션이면_다음달_0주차를_다음진행위치로_반환한다() {
		// given
		UUID memberId = UUID.randomUUID();
		GameSession gameSession = GameSession.builder()
			.memberId(memberId)
			.nickname("희망이")
			.gender(Gender.WOMAN)
			.build();
		gameSession.advanceTo(1, 4);
		given(gameSessionRepository.findInProgressByMemberId(memberId)).willReturn(Optional.of(gameSession));

		// when
		SessionSummaryResponse response = gameService.getSessionSummary(memberId);

		// then
		assertThat(response.hasActiveSession()).isTrue();
		assertThat(response.session()).isNotNull();
		assertThat(response.session().currentMonth()).isEqualTo(1);
		assertThat(response.session().currentWeek()).isEqualTo(4);
		assertThat(response.session().nextMonth()).isEqualTo(2);
		assertThat(response.session().nextWeek()).isEqualTo(0);
	}

	@Test
	void 활성세션이_없으면_새게임세션을_생성하고_프롤로그를_반환한다() {
		// given
		UUID memberId = UUID.randomUUID();
		CreateSessionRequest request = new CreateSessionRequest("희망이", "WOMAN");
		given(memberRepository.findByIdForUpdate(memberId)).willReturn(Optional.of(member(memberId)));
		given(gameSessionRepository.findInProgressByMemberId(memberId)).willReturn(Optional.empty());
		given(gameSessionRepository.save(any(GameSession.class))).willAnswer(invocation -> invocation.getArgument(0));
		stubPrologue();

		// when
		CreateSessionResponse response = gameService.createSession(memberId, request);

		// then
		ArgumentCaptor<GameSession> captor = ArgumentCaptor.forClass(GameSession.class);
		then(gameSessionRepository).should().save(captor.capture());
		GameSession savedSession = captor.getValue();

		assertThat(savedSession.getMemberId()).isEqualTo(memberId);
		assertThat(savedSession.getNickname()).isEqualTo("희망이");
		assertThat(savedSession.getGender()).isEqualTo(Gender.WOMAN);
		assertThat(savedSession.getCurrentMonth()).isEqualTo(1);
		assertThat(savedSession.getCurrentWeek()).isEqualTo(0);

		assertThat(response.nickname()).isEqualTo("희망이");
		assertThat(response.gender()).isEqualTo(Gender.WOMAN);
		PrologueEpisodeResult prologue = response.prologue();
		assertThat(prologue.episodeId()).isNotNull();
		assertThat(prologue.title()).isEqualTo("프롤로그");
		assertThat(prologue.scenes()).hasSize(1);
		assertThat(prologue.scenes().get(0).sceneOrder()).isEqualTo(1);
		assertThat(prologue.scenes().get(0).backgroundKey()).isEqualTo("bg-laptop-room");
		assertThat(prologue.scenes().get(0).dialogues()).hasSize(1);
		assertThat(prologue.scenes().get(0).dialogues().get(0).speaker()).isEqualTo(SpeakerType.ME);
		assertThat(prologue.scenes().get(0).dialogues().get(0).talk()).isEqualTo("내 이름은 희망이.");
	}

	@Test
	void 진행중인_세션이_이미_있으면_기존세션을_포기하고_새세션을_생성한다() {
		// given
		UUID memberId = UUID.randomUUID();
		CreateSessionRequest request = new CreateSessionRequest("희망이", "WOMAN");
		GameSession gameSession = GameSession.builder()
			.memberId(memberId)
			.nickname("희망이")
			.gender(Gender.WOMAN)
			.build();
		given(memberRepository.findByIdForUpdate(memberId)).willReturn(Optional.of(member(memberId)));
		given(gameSessionRepository.findInProgressByMemberId(memberId)).willReturn(Optional.of(gameSession));
		given(gameSessionRepository.save(any(GameSession.class))).willAnswer(invocation -> invocation.getArgument(0));
		stubPrologue();

		// when
		CreateSessionResponse response = gameService.createSession(memberId, request);

		// then
		assertThat(gameSession.getStatus()).isEqualTo(GameSessionStatus.ABANDONED);
		then(gameSessionRepository).should().save(any(GameSession.class));
		assertThat(response.nickname()).isEqualTo("희망이");
		assertThat(response.prologue().scenes()).hasSize(1);
		assertThat(response.prologue().scenes().get(0).dialogues().get(0).talk()).isEqualTo("내 이름은 희망이.");
	}

	@Test
	void 유효하지_않은_성별이면_예외가_발생한다() {
		// given
		UUID memberId = UUID.randomUUID();
		CreateSessionRequest request = new CreateSessionRequest("희망이", "UNKNOWN");
		given(memberRepository.findByIdForUpdate(memberId)).willReturn(Optional.of(member(memberId)));
		given(gameSessionRepository.findInProgressByMemberId(memberId)).willReturn(Optional.empty());

		// when // then
		assertThatThrownBy(() -> gameService.createSession(memberId, request))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(INVALID_GENDER);
	}

	@Test
	void 존재하지_않는_회원이면_예외가_발생한다() {
		// given
		UUID memberId = UUID.randomUUID();
		CreateSessionRequest request = new CreateSessionRequest("희망이", "WOMAN");
		given(memberRepository.findByIdForUpdate(memberId)).willReturn(Optional.empty());

		// when // then
		assertThatThrownBy(() -> gameService.createSession(memberId, request))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(MEMBER_NOT_FOUND);
	}

	private Member member(UUID memberId) {
		Member member = Member.builder()
			.provider(Provider.GOOGLE)
			.providerId("provider-id-" + memberId)
			.email("test@example.com")
			.name("테스트")
			.build();

		return member;
	}

	private void stubPrologue() {
		UUID episodeId = UUID.randomUUID();
		UUID assetId = UUID.randomUUID();

		Episode episode = mock(Episode.class);
		given(episode.getId()).willReturn(episodeId);
		given(episode.getTitle()).willReturn("프롤로그");

		EpisodeAsset asset = mock(EpisodeAsset.class);
		given(asset.getId()).willReturn(assetId);
		given(asset.getSceneOrder()).willReturn(1);
		given(asset.getBackgroundKey()).willReturn("bg-laptop-room");
		given(asset.getBgmKey()).willReturn("bgm-daily");

		Dialogue dialogue = mock(Dialogue.class);
		given(dialogue.getSpeaker()).willReturn(SpeakerType.ME);
		given(dialogue.getTalk()).willReturn("내 이름은 {nickname}.");
		given(dialogue.getCharacterKey()).willReturn("char-me");
		given(dialogue.getEmotion()).willReturn("neutral");
		given(dialogue.getSfxKey()).willReturn(null);

		given(episodeRepository.findByMonthAndWeekAndEpisodeType(1, 0, EpisodeType.PROLOGUE))
			.willReturn(Optional.of(episode));
		given(episodeAssetRepository.findByEpisodeIdOrderBySceneOrder(episodeId)).willReturn(List.of(asset));
		given(dialogueRepository.findByEpisodeAssetIdOrderByOrderIndex(assetId)).willReturn(List.of(dialogue));
	}
}
