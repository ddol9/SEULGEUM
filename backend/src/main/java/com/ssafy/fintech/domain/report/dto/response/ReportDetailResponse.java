package com.ssafy.fintech.domain.report.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;
import com.ssafy.fintech.domain.report.entity.enums.EndingGrade;

public record ReportDetailResponse(
	UUID reportId,
	UUID sessionId,
	EndingGrade endingGrade,
	int finalBalance,
	int impulseCount,
	int fraudCount,
	int financialBehaviorCount,
	ReportFeedbackResponse feedback,
	LocalDateTime createdAt) {

	public static ReportDetailResponse from(DiagnosisReport report) {
		return new ReportDetailResponse(
			report.getId(),
			report.getSessionId(),
			report.getEndingGrade(),
			report.getFinalBalance(),
			report.getImpulseCount(),
			report.getFraudCount(),
			report.getFinancialBehaviorCount(),
			ReportFeedbackResponse.from(report),
			report.getCreatedAt());
	}
}
