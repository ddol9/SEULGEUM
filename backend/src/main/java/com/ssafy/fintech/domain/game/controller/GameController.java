package com.ssafy.fintech.domain.game.controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.game.dto.request.CreateSessionRequest;
import com.ssafy.fintech.domain.game.dto.response.CreateSessionResponse;
import com.ssafy.fintech.domain.game.dto.response.SessionSummaryResponse;
import com.ssafy.fintech.domain.game.service.GameService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
public class GameController implements GameControllerDocs {

	private final GameService gameService;

	@Override
	@GetMapping
	public ResponseEntity<Response<SessionSummaryResponse>> getSessionSummary(@Login
	UUID memberId) {
		return Response.ok("세션 정보 조회 성공", gameService.getSessionSummary(memberId));
	}

	@Override
	@PostMapping
	public ResponseEntity<Response<CreateSessionResponse>> createSession(
		@Login
		UUID memberId,
		@Valid @RequestBody
		CreateSessionRequest request) {
		return Response.create("세션 생성 성공", gameService.createSession(memberId, request));
	}
}
