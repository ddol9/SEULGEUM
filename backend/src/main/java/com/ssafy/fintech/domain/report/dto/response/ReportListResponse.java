package com.ssafy.fintech.domain.report.dto.response;

import java.util.List;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;

public record ReportListResponse(List<ReportSummaryResponse> reports) {

	public static ReportListResponse from(List<DiagnosisReport> reports) {
		return new ReportListResponse(reports.stream()
			.map(ReportSummaryResponse::from)
			.toList());
	}
}
