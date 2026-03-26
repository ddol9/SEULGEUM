package com.ssafy.fintech.domain.report.dto.queue;

public record ReportSuccessPayload(
	String sessionId,
	String finKnowFeedback,
	String finActFeedback,
	String finImpulseFeedback,
	String finCheatFeedback,
	String finAllFeedback) {
}
