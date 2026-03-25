package com.ssafy.fintech.domain.game.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.game.dto.response.SavePointResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Game Session", description = "게임 세션 API")
public interface SavePointControllerDocs {

	@Operation(summary = "세이브 포인트", description = "현재 에피소드를 완료하고 Redis 캐시를 DB에 반영합니다. "
		+ "세션의 current_month/current_week를 기준으로 서버에서 처리합니다. "
		+ "week=0(퀴즈)은 quiz 답안 flush + 정답 보너스 계산, "
		+ "week=1~3(스토리)은 스토리 답안 + 가계부 flush, "
		+ "week=4(세미나)는 잔액 변동 없이 진행합니다.")
	ResponseEntity<Response<SavePointResponse>> savePoint(
		@Parameter(hidden = true) @Login
		UUID memberId,
		@Parameter(description = "게임 세션 ID") @PathVariable
		UUID sessionId);
}
