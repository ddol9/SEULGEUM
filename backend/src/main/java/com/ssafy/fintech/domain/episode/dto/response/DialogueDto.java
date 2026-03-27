package com.ssafy.fintech.domain.episode.dto.response;

import com.ssafy.fintech.domain.episode.entity.ChoiceResultDialogue;
import com.ssafy.fintech.domain.episode.entity.Dialogue;
import com.ssafy.fintech.domain.episode.entity.enums.SpeakerType;

public record DialogueDto(
	Integer dialogueOrder,
	String speaker,
	String talk,
	String characterKey,
	String emotion,
	String sfxKey,
	String backgroundKey,
	String backgroundSubKey) {

	public static DialogueDto from(Dialogue dialogue, String nickname) {
		return new DialogueDto(
			dialogue.getOrderIndex(),
			resolveDisplaySpeaker(dialogue.getSpeaker(), dialogue.getCharacterKey(), nickname),
			dialogue.getTalk().replace("{nickname}", nickname),
			dialogue.getCharacterKey(),
			dialogue.getEmotion(),
			dialogue.getSfxKey(),
			null,
			null);
	}

	public static DialogueDto from(ChoiceResultDialogue dialogue, String nickname) {
		return new DialogueDto(
			dialogue.getOrderIndex(),
			resolveDisplaySpeaker(dialogue.getSpeaker(), dialogue.getCharacterKey(), nickname),
			dialogue.getTalk().replace("{nickname}", nickname),
			dialogue.getCharacterKey(),
			dialogue.getEmotion(),
			dialogue.getSfxKey(),
			dialogue.getBackgroundKey(),
			dialogue.getBackgroundSubKey());
	}

	private static String resolveDisplaySpeaker(SpeakerType speaker, String characterKey, String nickname) {
		if (speaker == null)
			return "???";
		return switch (speaker) {
			case ME -> nickname;
			case MOM -> "엄마";
			case PARTNER -> "girl_friend".equals(characterKey) ? "여자친구" : "남자친구";
			case NPC -> switch (characterKey != null ? characterKey : "") {
				case "coworker" -> "동료";
				case "alumnus" -> "동창";
				case "acquaintance" -> "지인";
				case "mom" -> "엄마(?)";
				default -> "???";
			};
			default -> "???";
		};
	}
}
