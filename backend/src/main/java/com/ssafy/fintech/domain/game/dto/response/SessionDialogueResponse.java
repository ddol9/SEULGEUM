package com.ssafy.fintech.domain.game.dto.response;

import com.ssafy.fintech.domain.episode.entity.enums.SpeakerType;

public record SessionDialogueResponse(
	SpeakerType speaker,
	String talk,
	String characterKey,
	String emotion,
	String sfxKey) {

	public static SessionDialogueResponse of(
		SpeakerType speaker,
		String talk,
		String characterKey,
		String emotion,
		String sfxKey) {
		return new SessionDialogueResponse(speaker, talk, characterKey, emotion, sfxKey);
	}
}
