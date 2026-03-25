package com.ssafy.fintech.domain.game.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.game.dto.response.SavePointResponse;
import com.ssafy.fintech.domain.game.service.GameService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
public class SavePointController implements SavePointControllerDocs {

	private final GameService gameService;

	@Override
	@PostMapping("/{sessionId}/save-point")
	public ResponseEntity<Response<SavePointResponse>> savePoint(
		@Login
		UUID memberId,
		@PathVariable
		UUID sessionId) {
		return Response.ok("세이브 포인트 완료", gameService.savePoint(memberId, sessionId));
	}
}
