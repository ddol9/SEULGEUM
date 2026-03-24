package com.ssafy.fintech.domain.quiz.dto.response;

public record QuizAnswerResponse(
	boolean isCorrect,
	String description) {
}
