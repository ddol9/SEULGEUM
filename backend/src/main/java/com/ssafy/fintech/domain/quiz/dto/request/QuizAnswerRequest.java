package com.ssafy.fintech.domain.quiz.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record QuizAnswerRequest(
	@NotNull
	UUID questionId,
	@NotNull
	UUID choiceId) {
}
