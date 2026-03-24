package com.ssafy.fintech.domain.quiz.dto.response;

import java.util.UUID;

public record CachedQuizAnswerDto(
	UUID questionId,
	UUID choiceId,
	boolean isCorrect) {
}
