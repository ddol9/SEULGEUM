package com.ssafy.fintech.domain.game.dto.response;

import java.util.UUID;

import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;

public record ActiveSessionDetailResponse(
	UUID sessionId,
	GameSessionStatus status,
	int currentMonth,
	int currentWeek,
	Integer nextMonth,
	Integer nextWeek,
	int balance) {

	public static ActiveSessionDetailResponse of(
		GameSession gameSession,
		Integer nextMonth,
		Integer nextWeek) {
		return new ActiveSessionDetailResponse(
			gameSession.getId(),
			gameSession.getStatus(),
			gameSession.getCurrentMonth(),
			gameSession.getCurrentWeek(),
			nextMonth,
			nextWeek,
			gameSession.getBalance());
	}
}
