package com.ssafy.fintech.domain.auth.controller;

import java.util.Map;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.ResponseEntity;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.auth.dto.request.TokenRequest;
import com.ssafy.fintech.domain.auth.dto.response.AccessTokenResponse;
import com.ssafy.fintech.domain.auth.dto.response.TokenResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Auth", description = "인증 API")
public interface AuthControllerDocs {

	@Operation(summary = "Access Token 발급", description = "OAuth2 로그인 후 발급된 1회용 임시코드(30초 TTL)를 Access Token으로 교환합니다.")
	@RequestBody(required = true, content = @Content(mediaType = "application/json", schema = @Schema(implementation = TokenRequest.class), examples = @ExampleObject(name = "임시코드 교환 요청", value = """
		{
		  "code": "550e8400-e29b-41d4-a716-446655440000"
		}
		""")))
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "로그인 성공", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 200,
			  "message": "로그인 성공",
			  "data": {
			    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
			    "memberId": "2bda4962-1e23-43e5-ada0-1857a7aeecc6",
			    "name": "홍길동",
			    "email": "hong@example.com",
			    "hasActiveSession": false
			  }
			}
			"""))),
		@ApiResponse(responseCode = "401", description = "유효하지 않거나 만료된 임시코드", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 401,
			  "code": "INVALID_AUTH_CODE",
			  "message": "유효하지 않거나 만료된 인증 코드입니다.",
			  "errors": []
			}
			""")))
	})
	@SecurityRequirements
	ResponseEntity<Response<TokenResponse>> exchangeAuthCode(
		@org.springframework.web.bind.annotation.RequestBody
		TokenRequest request,
		@Parameter(hidden = true)
		HttpServletResponse response);

	@Operation(summary = "Access Token 재발급", description = "HttpOnly Cookie에 담긴 Refresh Token으로 새 Access Token을 발급합니다. Authorization 헤더 불필요.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "토큰 재발급 성공", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 200,
			  "message": "토큰 재발급 성공",
			  "data": {
			    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
			  }
			}
			"""))),
		@ApiResponse(responseCode = "401", description = "Refresh Token 만료 또는 불일치", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 401,
			  "code": "REFRESH_TOKEN_EXPIRED",
			  "message": "인증 정보가 만료되었습니다. 다시 로그인해주세요.",
			  "errors": []
			}
			"""))),
		@ApiResponse(responseCode = "400", description = "refreshToken 쿠키 누락", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 400,
			  "code": "MISSING_COOKIE",
			  "message": "필수 쿠키가 누락되었습니다.",
			  "errors": []
			}
			""")))
	})
	@SecurityRequirements
	ResponseEntity<Response<AccessTokenResponse>> reissue(
		@Parameter(in = ParameterIn.COOKIE, name = "refreshToken", description = "HttpOnly 쿠키로 자동 전송되는 Refresh Token", required = true, schema = @Schema(type = "string"))
		String refreshToken);

	@Operation(summary = "로그아웃", description = "Redis의 Refresh Token을 삭제하고 쿠키를 만료합니다. Authorization 헤더 필수.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "로그아웃 성공", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 200,
			  "message": "로그아웃 성공",
			  "data": {}
			}
			"""))),
		@ApiResponse(responseCode = "401", description = "유효하지 않은 Access Token", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 401,
			  "code": "INVALID_TOKEN",
			  "message": "유효하지 않은 토큰입니다.",
			  "errors": []
			}
			""")))
	})
	ResponseEntity<Response<Map<String, Object>>> logout(
		@Parameter(hidden = true) @Login
		UUID memberId,
		@Parameter(hidden = true)
		HttpServletRequest request,
		HttpServletResponse response);
}
