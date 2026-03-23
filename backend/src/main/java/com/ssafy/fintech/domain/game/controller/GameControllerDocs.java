package com.ssafy.fintech.domain.game.controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.game.dto.request.CreateSessionRequest;
import com.ssafy.fintech.domain.game.dto.response.CreateSessionResponse;
import com.ssafy.fintech.domain.game.dto.response.SessionSummaryResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Game Session", description = "게임 세션 API")
public interface GameControllerDocs {

	@Operation(summary = "메인 페이지 세션 정보 조회", description = "진행 중인 게임 세션이 있으면 이어하기 정보를 반환합니다.")
	ResponseEntity<Response<SessionSummaryResponse>> getSessionSummary(@Parameter(hidden = true) @Login
	UUID memberId);

	@Operation(summary = "새 게임 세션 생성", description = "닉네임과 성별을 입력받아 게임 세션과 프롤로그를 생성합니다.")
	ResponseEntity<Response<CreateSessionResponse>> createSession(
		@Parameter(hidden = true) @Login
		UUID memberId,
		@Valid @RequestBody
		CreateSessionRequest request);
}
