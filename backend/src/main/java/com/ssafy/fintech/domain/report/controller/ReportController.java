package com.ssafy.fintech.domain.report.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.report.dto.response.ReportAcceptedResponse;
import com.ssafy.fintech.domain.report.service.ReportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
public class ReportController implements ReportControllerDocs {

	private final ReportService reportService;

	@Override
	@PostMapping("/{sessionId}/reports")
	public ResponseEntity<Response<ReportAcceptedResponse>> requestReport(
		@Login
		UUID memberId,
		@PathVariable
		UUID sessionId) {
		return Response.accepted("보고서 생성 요청 완료", reportService.requestReport(memberId, sessionId));
	}
}
