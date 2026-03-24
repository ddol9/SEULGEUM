package com.ssafy.fintech.domain.episode.dto.response;

import java.util.List;
import java.util.UUID;

import com.ssafy.fintech.domain.quiz.entity.QuizQuestion;

public record QuizQuestionDto(UUID questionId, int questionOrder, String questionText,
	List<QuizChoiceDto> choices) {

	public static QuizQuestionDto of(QuizQuestion question, List<QuizChoiceDto> choices) {
		return new QuizQuestionDto(
			question.getId(),
			question.getQuestionNumber(),
			question.getQuestionText(),
			choices);
	}
}
