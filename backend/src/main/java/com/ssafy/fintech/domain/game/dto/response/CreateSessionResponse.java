package com.ssafy.fintech.domain.game.dto.response;

import java.util.List;
import java.util.UUID;

import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.Gender;

public record CreateSessionResponse(
	UUID sessionId,
	String nickname,
	Gender gender,
	List<SessionDialogueResponse> prologue) {

	public static CreateSessionResponse of(GameSession gameSession, List<SessionDialogueResponse> prologue) {
		return new CreateSessionResponse(
			gameSession.getId(),
			gameSession.getNickname(),
			gameSession.getGender(),
			prologue);
	}
}
