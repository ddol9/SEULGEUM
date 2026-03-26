package com.ssafy.fintech.domain.report.dto.queue;

public record ReportSuccessPayload(
	String sessionId,
	FeedbackPayload feedback) {

	public record FeedbackPayload(
		String FinKnow,
		String FinAct,
		String FinImpulse,
		String FinCheat,
		String FinAll) {
	}
}
