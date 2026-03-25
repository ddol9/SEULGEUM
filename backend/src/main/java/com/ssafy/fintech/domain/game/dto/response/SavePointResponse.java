package com.ssafy.fintech.domain.game.dto.response;

public record SavePointResponse(
	int balance,
	int balanceDelta,
	int savedMonth,
	int savedWeek,
	Integer nextMonth,
	Integer nextWeek) {
}
