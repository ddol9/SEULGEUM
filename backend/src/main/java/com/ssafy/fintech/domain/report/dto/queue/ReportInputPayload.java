package com.ssafy.fintech.domain.report.dto.queue;

import java.util.List;

public record ReportInputPayload(
	String sessionId,
	int retryCount,
	int finalBalance,
	String endingGrade,
	int impulseCount,
	int fraudCount,
	int financialBehaviorCount,
	List<StoryChoicePayload> storyChoices,
	List<WrongQuestionPayload> quizResults) {
}
