package com.ssafy.fintech.domain.game.dto.response;

public record SessionSummaryResponse(
	boolean hasActiveSession,
	ActiveSessionDetailResponse session) {

	public static SessionSummaryResponse empty() {
		return new SessionSummaryResponse(false, null);
	}

	public static SessionSummaryResponse of(ActiveSessionDetailResponse session) {
		return new SessionSummaryResponse(true, session);
	}
}
