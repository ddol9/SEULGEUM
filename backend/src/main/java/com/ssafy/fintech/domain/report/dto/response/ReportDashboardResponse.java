package com.ssafy.fintech.domain.report.dto.response;

import java.util.List;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;

public record ReportDashboardResponse(List<ReportDashboardSummaryResponse> reports) {

	public static ReportDashboardResponse from(List<DiagnosisReport> reports) {
		return new ReportDashboardResponse(reports.stream()
			.map(ReportDashboardSummaryResponse::from)
			.toList());
	}
}
