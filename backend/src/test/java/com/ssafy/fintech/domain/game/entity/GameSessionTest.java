package com.ssafy.fintech.domain.game.entity;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;
import com.ssafy.fintech.domain.game.entity.enums.Gender;

class GameSessionTest {

	@Test
	void 새_세션은_1월_0주차에서_시작한다() {
		// given
		GameSession gameSession = GameSession.builder()
			.memberId(UUID.randomUUID())
			.nickname("희망이")
			.gender(Gender.WOMAN)
			.build();

		// then
		assertThat(gameSession.getCurrentMonth()).isEqualTo(1);
		assertThat(gameSession.getCurrentWeek()).isEqualTo(0);
	}

	@Test
	void 이미_완료된_세션을_다시_완료하면_비즈니스_예외가_발생한다() {
		// given
		GameSession gameSession = GameSession.builder()
			.memberId(UUID.randomUUID())
			.nickname("희망이")
			.gender(Gender.WOMAN)
			.build();
		gameSession.complete();

		// when // then
		assertThatThrownBy(gameSession::complete)
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(SESSION_ALREADY_COMPLETED);
	}

	@Test
	void 이미_포기된_세션을_다시_포기하면_비즈니스_예외가_발생한다() {
		// given
		GameSession gameSession = GameSession.builder()
			.memberId(UUID.randomUUID())
			.nickname("희망이")
			.gender(Gender.WOMAN)
			.build();
		gameSession.abandon();

		// when // then
		assertThatThrownBy(gameSession::abandon)
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(SESSION_ALREADY_ABANDONED);
	}

	@Test
	void 세션을_완료상태로_변경할_수_있다() {
		// given
		GameSession gameSession = GameSession.builder()
			.memberId(UUID.randomUUID())
			.nickname("희망이")
			.gender(Gender.WOMAN)
			.build();

		// when
		gameSession.complete();

		// then
		assertThat(gameSession.getStatus()).isEqualTo(GameSessionStatus.COMPLETED);
	}

	@Test
	void 포기된_세션은_완료상태로_변경할_수_없다() {
		// given
		GameSession gameSession = GameSession.builder()
			.memberId(UUID.randomUUID())
			.nickname("희망이")
			.gender(Gender.WOMAN)
			.build();
		gameSession.abandon();

		// when // then
		assertThatThrownBy(gameSession::complete)
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(INVALID_SESSION_STATUS_TRANSITION);
	}

	@Test
	void 세션을_포기상태로_변경할_수_있다() {
		// given
		GameSession gameSession = GameSession.builder()
			.memberId(UUID.randomUUID())
			.nickname("희망이")
			.gender(Gender.WOMAN)
			.build();

		// when
		gameSession.abandon();

		// then
		assertThat(gameSession.getStatus()).isEqualTo(GameSessionStatus.ABANDONED);
	}

	@Test
	void 완료된_세션은_포기상태로_변경할_수_없다() {
		// given
		GameSession gameSession = GameSession.builder()
			.memberId(UUID.randomUUID())
			.nickname("희망이")
			.gender(Gender.WOMAN)
			.build();
		gameSession.complete();

		// when // then
		assertThatThrownBy(gameSession::abandon)
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(INVALID_SESSION_STATUS_TRANSITION);
	}

	@Test
	void 닉네임이_비어있으면_비즈니스_예외가_발생한다() {
		// when // then
		assertThatThrownBy(() -> GameSession.builder()
			.memberId(UUID.randomUUID())
			.nickname(" ")
			.gender(Gender.WOMAN)
			.build())
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(INVALID_SESSION_NICKNAME);
	}

	@Test
	void 월이_범위를_벗어나면_비즈니스_예외가_발생한다() {
		// given
		GameSession gameSession = GameSession.builder()
			.memberId(UUID.randomUUID())
			.nickname("희망이")
			.gender(Gender.WOMAN)
			.build();

		// when // then
		assertThatThrownBy(() -> gameSession.advanceTo(7, 1))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(INVALID_SESSION_MONTH);
	}

	@Test
	void 주차가_범위를_벗어나면_비즈니스_예외가_발생한다() {
		// given
		GameSession gameSession = GameSession.builder()
			.memberId(UUID.randomUUID())
			.nickname("희망이")
			.gender(Gender.WOMAN)
			.build();

		// when // then
		assertThatThrownBy(() -> gameSession.advanceTo(1, 5))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(INVALID_SESSION_WEEK);
	}
}
