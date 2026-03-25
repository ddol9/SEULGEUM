package com.ssafy.fintech.domain.report.dto.queue;

public record WrongQuestionPayload(
	String questionText,
	String explanation) {
}
