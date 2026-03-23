package com.ssafy.fintech.domain.game.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ssafy.fintech.common.exception.BusinessException;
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
	void 활성세션이_없으면_새게임세션을_생성하고_프롤로그를_반환한다() {
		// given
		UUID memberId = UUID.randomUUID();
		CreateSessionRequest request = new CreateSessionRequest("희망이", "WOMAN");
		given(memberRepository.findByIdForUpdate(memberId)).willReturn(Optional.of(member(memberId)));
		given(gameSessionRepository.findInProgressByMemberId(memberId)).willReturn(Optional.empty());
		given(gameSessionRepository.save(any(GameSession.class))).willAnswer(invocation -> invocation.getArgument(0));

		// when
		CreateSessionResponse response = gameService.createSession(memberId, request);

		// then
		ArgumentCaptor<GameSession> captor = ArgumentCaptor.forClass(GameSession.class);
		then(gameSessionRepository).should().save(captor.capture());
		GameSession savedSession = captor.getValue();

		assertThat(savedSession.getMemberId()).isEqualTo(memberId);
		assertThat(savedSession.getNickname()).isEqualTo("희망이");
		assertThat(savedSession.getGender()).isEqualTo(Gender.WOMAN);

		assertThat(response.nickname()).isEqualTo("희망이");
		assertThat(response.gender()).isEqualTo(Gender.WOMAN);
		assertThat(response.prologue()).hasSize(2);
		assertThat(response.prologue().get(0).speaker().name()).isEqualTo("SYSTEM");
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

		// when
		CreateSessionResponse response = gameService.createSession(memberId, request);

		// then
		assertThat(gameSession.getStatus()).isEqualTo(GameSessionStatus.ABANDONED);
		then(gameSessionRepository).should().save(any(GameSession.class));
		assertThat(response.nickname()).isEqualTo("희망이");
		assertThat(response.prologue()).hasSize(2);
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
}
