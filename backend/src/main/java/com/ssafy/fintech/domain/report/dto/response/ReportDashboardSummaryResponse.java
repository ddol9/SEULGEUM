package com.ssafy.fintech.domain.report.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;
import com.ssafy.fintech.domain.report.entity.enums.EndingGrade;

public record ReportDashboardSummaryResponse(
	UUID reportId,
	EndingGrade endingGrade,
	int finalBalance,
	int impulseCount,
	int fraudCount,
	int financialBehaviorCount,
	LocalDateTime createdAt) {

	public static ReportDashboardSummaryResponse from(DiagnosisReport report) {
		return new ReportDashboardSummaryResponse(
			report.getId(),
			report.getEndingGrade(),
			report.getFinalBalance(),
			report.getImpulseCount(),
			report.getFraudCount(),
			report.getFinancialBehaviorCount(),
			report.getCreatedAt());
	}
}
