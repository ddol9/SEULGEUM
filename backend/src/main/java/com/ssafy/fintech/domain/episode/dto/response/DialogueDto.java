package com.ssafy.fintech.domain.episode.dto.response;

import com.ssafy.fintech.domain.episode.entity.ChoiceResultDialogue;
import com.ssafy.fintech.domain.episode.entity.Dialogue;
import com.ssafy.fintech.domain.episode.entity.enums.SpeakerType;

public record DialogueDto(
	Integer dialogueOrder,
	SpeakerType speaker,
	String talk,
	String characterKey,
	String emotion,
	String sfxKey) {

	public static DialogueDto from(ChoiceResultDialogue choiceResultDialogue) {
		return new DialogueDto(
			choiceResultDialogue.getOrderIndex(),
			choiceResultDialogue.getSpeaker(),
			choiceResultDialogue.getTalk(),
			choiceResultDialogue.getCharacterKey(),
			choiceResultDialogue.getEmotion(),
			choiceResultDialogue.getSfxKey());
	}

	public static DialogueDto from(Dialogue dialogue) {
		return new DialogueDto(
			dialogue.getOrderIndex(),
			dialogue.getSpeaker(),
			dialogue.getTalk(),
			dialogue.getCharacterKey(),
			dialogue.getEmotion(),
			dialogue.getSfxKey());
	}

	public static DialogueDto fromWithNickname(Dialogue dialogue, String nickname) {
		return new DialogueDto(
			dialogue.getOrderIndex(),
			dialogue.getSpeaker(),
			dialogue.getTalk().replace("{nickname}", nickname),
			dialogue.getCharacterKey(),
			dialogue.getEmotion(),
			dialogue.getSfxKey());
	}
}
