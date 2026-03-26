package com.ssafy.fintech.domain.report.dto.queue;

import java.util.List;

public record ReportInputPayload(
	String sessionId,
	int retryCount,
	int finalBalance,
	List<StoryChoicePayload> storyChoices,
	QuizSummaryPayload quizSummary) {
}
