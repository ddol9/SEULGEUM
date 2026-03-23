package com.ssafy.fintech.domain.episode.dto.response;

import java.util.List;

import com.ssafy.fintech.domain.episode.entity.ChoiceResultDialogue;

public record ChoiceResultResponse(
	Integer balanceDelta,
	Integer balanceAfter,
	List<DialogueDto> resultDialogues) {
	public static ChoiceResultResponse of(
		Integer balanceDelta,
		Integer balanceAfter,
		List<ChoiceResultDialogue> dialogues) {

		return new ChoiceResultResponse(
			balanceDelta,
			balanceAfter,
			dialogues.stream().map(DialogueDto::from).toList());
	}
}
