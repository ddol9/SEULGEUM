package com.ssafy.fintech.domain.report.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;
import com.ssafy.fintech.domain.report.entity.enums.EndingGrade;
import com.ssafy.fintech.domain.report.entity.enums.ReportStatus;

public record ReportSummaryResponse(
	UUID reportId,
	UUID sessionId,
	EndingGrade endingGrade,
	int finalBalance,
	int impulseCount,
	int fraudCount,
	int financialBehaviorCount,
	ReportStatus reportStatus,
	LocalDateTime createdAt) {

	public static ReportSummaryResponse from(DiagnosisReport report) {
		return new ReportSummaryResponse(
			report.getId(),
			report.getSessionId(),
			report.getEndingGrade(),
			report.getFinalBalance(),
			report.getImpulseCount(),
			report.getFraudCount(),
			report.getFinancialBehaviorCount(),
			report.getStatus(),
			report.getCreatedAt());
	}
}
