package com.ssafy.fintech.domain.episode.dto.response;

import java.util.UUID;

import com.ssafy.fintech.domain.quiz.entity.QuizChoice;

public record QuizChoiceDto(UUID choiceId, String choiceText) {

	public static QuizChoiceDto from(QuizChoice choice) {
		return new QuizChoiceDto(choice.getId(), choice.getChoiceText());
	}
}
