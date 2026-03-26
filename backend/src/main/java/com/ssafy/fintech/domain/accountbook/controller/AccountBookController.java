package com.ssafy.fintech.domain.accountbook.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.accountbook.dto.response.MonthlyAccountBookResponse;
import com.ssafy.fintech.domain.accountbook.service.AccountBookService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/sessions/{sessionId}/account-book")
@RequiredArgsConstructor
public class AccountBookController implements AccountBookControllerDocs {

	private final AccountBookService accountBookService;

	@Override
	@GetMapping
	public ResponseEntity<Response<MonthlyAccountBookResponse>> getMonthlyAccountBook(
		@Login
		UUID memberId,
		@PathVariable
		UUID sessionId,
		@RequestParam
		int month) {
		return Response.ok("월별 가계부 조회 성공",
			accountBookService.getMonthlyAccountBook(memberId, sessionId, month));
	}
}
