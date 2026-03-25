package com.ssafy.fintech.domain.report.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.report.dto.response.ReportAcceptedResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportDashboardResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportListResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Report", description = "진단 보고서 API")
public interface ReportControllerDocs {

	@Operation(summary = "보고서 목록 조회", description = "현재 로그인한 회원의 전체 보고서 목록을 생성일 내림차순으로 반환합니다.")
	ResponseEntity<Response<ReportListResponse>> getReports(@Parameter(hidden = true) @Login
	UUID memberId);

	@Operation(summary = "보고서 비교 조회", description = "현재 로그인한 회원의 최근 7개 보고서를 생성일 오름차순으로 반환합니다.")
	ResponseEntity<Response<ReportDashboardResponse>> getReportDashboard(@Parameter(hidden = true) @Login
	UUID memberId);

	@Operation(summary = "보고서 상세 조회", description = "특정 세션의 보고서를 조회합니다. 생성 중이면 202를 반환합니다.")
	ResponseEntity<?> getReport(@Parameter(hidden = true) @Login
	UUID memberId, UUID sessionId);

	@Operation(summary = "보고서 생성 요청", description = "완료된 세션의 AI 진단 보고서 생성을 요청합니다. 비동기로 처리되며 202를 반환합니다.")
	ResponseEntity<Response<ReportAcceptedResponse>> requestReport(@Parameter(hidden = true) @Login
	UUID memberId, UUID sessionId);
}
