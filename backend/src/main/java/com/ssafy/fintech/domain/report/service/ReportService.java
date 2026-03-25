package com.ssafy.fintech.domain.report.service;

import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.report.dto.response.ReportAcceptedResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportDashboardResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportDetailResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportListResponse;

public interface ReportService {

	ReportAcceptedResponse requestReport(UUID memberId, UUID sessionId);

	ReportListResponse getReports(UUID memberId);

	ReportDashboardResponse getReportDashboard(UUID memberId);

	Optional<ReportDetailResponse> getReport(UUID memberId, UUID sessionId);
}
