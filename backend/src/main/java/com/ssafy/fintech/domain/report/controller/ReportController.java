package com.ssafy.fintech.domain.report.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.report.dto.response.ReportAcceptedResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportDashboardResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportListResponse;
import com.ssafy.fintech.domain.report.service.ReportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class ReportController implements ReportControllerDocs {

	private final ReportService reportService;

	@Override
	@GetMapping("/reports")
	public ResponseEntity<Response<ReportListResponse>> getReports(@Login
	UUID memberId) {
		return Response.ok("보고서 목록 조회 성공", reportService.getReports(memberId));
	}

	@Override
	@GetMapping("/reports/dashboard")
	public ResponseEntity<Response<ReportDashboardResponse>> getReportDashboard(@Login
	UUID memberId) {
		return Response.ok("보고서 비교 조회 성공", reportService.getReportDashboard(memberId));
	}

	@Override
	@GetMapping("/sessions/{sessionId}/reports")
	public ResponseEntity<?> getReport(
		@Login
		UUID memberId,
		@PathVariable
		UUID sessionId) {
		return reportService.getReport(memberId, sessionId)
			.<ResponseEntity<?>>map(report -> Response.ok("보고서 조회 성공", report))
			.orElseGet(() -> Response.accepted("보고서 생성 중입니다.", Map.of()));
	}

	@Override
	@PostMapping("/sessions/{sessionId}/reports")
	public ResponseEntity<Response<ReportAcceptedResponse>> requestReport(
		@Login
		UUID memberId,
		@PathVariable
		UUID sessionId) {
		return Response.accepted("보고서 생성 요청 완료", reportService.requestReport(memberId, sessionId));
	}
}
