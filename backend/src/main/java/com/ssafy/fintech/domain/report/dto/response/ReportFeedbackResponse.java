package com.ssafy.fintech.domain.report.dto.response;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;

public record ReportFeedbackResponse(
	String finKnow,
	String finAct,
	String finImpulse,
	String finCheat,
	String finAll) {

	public static ReportFeedbackResponse from(DiagnosisReport report) {
		return new ReportFeedbackResponse(
			report.getFinKnowFeedback(),
			report.getFinActFeedback(),
			report.getFinImpulseFeedback(),
			report.getFinCheatFeedback(),
			report.getFinAllFeedback());
	}
}
