package com.ssafy.fintech.domain.game.dto.response;

import java.util.UUID;

import com.ssafy.fintech.domain.episode.dto.response.PrologueEpisodeResult;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.Gender;

public record CreateSessionResponse(
	UUID sessionId,
	String nickname,
	Gender gender,
	PrologueEpisodeResult prologue) {

	public static CreateSessionResponse of(GameSession gameSession, PrologueEpisodeResult prologue) {
		return new CreateSessionResponse(
			gameSession.getId(),
			gameSession.getNickname(),
			gameSession.getGender(),
			prologue);
	}
}
