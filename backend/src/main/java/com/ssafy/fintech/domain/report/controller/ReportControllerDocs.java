package com.ssafy.fintech.domain.report.controller;

import java.util.UUID;

import com.ssafy.fintech.common.auth.annotation.Login;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.ResponseEntity;

import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.report.dto.response.ReportAcceptedResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Report", description = "진단 보고서 API")
public interface ReportControllerDocs {

	@Operation(summary = "보고서 생성 요청", description = "완료된 세션의 AI 진단 보고서 생성을 요청합니다. 비동기로 처리되며 202를 반환합니다.")
	ResponseEntity<Response<ReportAcceptedResponse>> requestReport(@Parameter(hidden = true) @Login UUID memberId, UUID sessionId);
}
