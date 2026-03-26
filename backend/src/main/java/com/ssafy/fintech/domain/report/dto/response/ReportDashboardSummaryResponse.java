package com.ssafy.fintech.domain.report.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;
import com.ssafy.fintech.domain.report.entity.enums.EndingGrade;

public record ReportDashboardSummaryResponse(
	UUID reportId,
	UUID sessionId,
	EndingGrade endingGrade,
	int finalBalance,
	int impulseCount,
	int fraudCount,
	int financialBehaviorCount,
	DashboardFeedback feedback,
	LocalDateTime createdAt) {

	public record DashboardFeedback(String finAll) {
	}

	public static ReportDashboardSummaryResponse from(DiagnosisReport report) {
		return new ReportDashboardSummaryResponse(
			report.getId(),
			report.getSessionId(),
			report.getEndingGrade(),
			report.getFinalBalance(),
			report.getImpulseCount(),
			report.getFraudCount(),
			report.getFinancialBehaviorCount(),
			new DashboardFeedback(report.getFinAllFeedback()),
			report.getCreatedAt());
	}
}
