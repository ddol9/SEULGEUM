package com.ssafy.fintech.domain.report.dto.queue;

import java.util.List;

public record QuizSummaryPayload(
	int totalCount,
	int correctCount,
	List<WrongQuestionPayload> wrongQuestions) {
}
