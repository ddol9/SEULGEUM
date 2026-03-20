package com.ssafy.fintech.domain.auth.controller;

import java.util.Map;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.auth.config.JwtProperties;
import com.ssafy.fintech.common.auth.util.CookieUtils;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.auth.dto.request.TokenRequest;
import com.ssafy.fintech.domain.auth.dto.response.AccessTokenResponse;
import com.ssafy.fintech.domain.auth.dto.response.TokenResponse;
import com.ssafy.fintech.domain.auth.service.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController implements AuthControllerDocs {

	private final AuthService authService;
	private final JwtProperties jwtProperties;

	@PostMapping("/token")
	@Override
	public ResponseEntity<Response<TokenResponse>> exchangeAuthCode(@RequestBody @Valid
	TokenRequest request,
		HttpServletResponse response) {
		TokenResponse tokenResponse = authService.exchangeAuthCode(request);
		response.addHeader(HttpHeaders.SET_COOKIE,
			CookieUtils.createRefreshTokenCookie(tokenResponse.refreshToken(), jwtProperties).toString());
		return Response.ok("로그인 성공", tokenResponse);
	}

	@PostMapping("/reissue")
	@Override
	public ResponseEntity<Response<AccessTokenResponse>> reissue(
		@CookieValue(name = CookieUtils.REFRESH_TOKEN_COOKIE)
		String refreshToken) {
		AccessTokenResponse tokenResponse = authService.reissue(refreshToken);
		return Response.ok("토큰 재발급 성공", tokenResponse);
	}

	@PostMapping("/logout")
	@Override
	public ResponseEntity<Response<Map<String, Object>>> logout(@Login
	UUID memberId, HttpServletRequest request,
		HttpServletResponse response) {
		String accessToken = resolveToken(request);
		authService.logout(memberId, accessToken);
		response.addHeader(HttpHeaders.SET_COOKIE, CookieUtils.expireRefreshTokenCookie().toString());
		return Response.ok("로그아웃 성공");
	}

	private String resolveToken(HttpServletRequest request) {
		String bearer = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
			return bearer.substring(7);
		}
		return null;
	}
}
