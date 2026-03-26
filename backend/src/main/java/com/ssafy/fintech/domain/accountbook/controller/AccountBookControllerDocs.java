package com.ssafy.fintech.domain.accountbook.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.accountbook.dto.response.MonthlyAccountBookResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Account Book", description = "가계부 API")
public interface AccountBookControllerDocs {

	@Operation(summary = "월별 가계부 조회", description = "특정 세션의 월별 가계부를 조회합니다.")
	ResponseEntity<Response<MonthlyAccountBookResponse>> getMonthlyAccountBook(
		@Parameter(hidden = true) @Login
		UUID memberId,
		UUID sessionId,
		int month);
}
