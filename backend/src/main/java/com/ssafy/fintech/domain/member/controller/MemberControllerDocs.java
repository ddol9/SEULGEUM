package com.ssafy.fintech.domain.member.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.member.dto.response.MemberDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Member", description = "회원 API")
public interface MemberControllerDocs {

	@Operation(summary = "내 정보 조회", description = "현재 로그인한 회원의 정보를 조회합니다. Authorization 헤더 필수.", security = @SecurityRequirement(name = "bearerAuth"))
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "회원 정보 조회 성공", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 200,
			  "message": "회원 정보 조회 성공",
			  "data": {
			    "memberId": "550e8400-e29b-41d4-a716-446655440000",
			    "provider": "GOOGLE",
			    "name": "홍길동",
			    "email": "hong@example.com",
			    "createdAt": "2025-01-01T09:00:00"
			  }
			}
			"""))),
		@ApiResponse(responseCode = "401", description = "유효하지 않은 Access Token", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 401,
			  "code": "INVALID_TOKEN",
			  "message": "유효하지 않은 토큰입니다.",
			  "errors": []
			}
			"""))),
		@ApiResponse(responseCode = "404", description = "존재하지 않는 회원", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 404,
			  "code": "MEMBER_NOT_FOUND",
			  "message": "존재하지 않는 회원입니다.",
			  "errors": []
			}
			""")))
	})
	ResponseEntity<Response<MemberDto>> getMyInfo(@Parameter(hidden = true) @Login
	UUID memberId);
}
