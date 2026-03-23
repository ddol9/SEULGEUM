package com.ssafy.fintech.common.auth.util;

import org.springframework.http.ResponseCookie;

import com.ssafy.fintech.common.auth.config.JwtProperties;

public class CookieUtils {

	public static final String REFRESH_TOKEN_COOKIE = "refreshToken";

	private CookieUtils() {}

	public static ResponseCookie createRefreshTokenCookie(String refreshToken, JwtProperties jwtProperties) {
		long maxAgeSeconds = jwtProperties.getRefresh().getExpiration() / 1000;
		return ResponseCookie.from(REFRESH_TOKEN_COOKIE, refreshToken)
			.httpOnly(true)
			.path("/")
			.maxAge(maxAgeSeconds)
			.secure(jwtProperties.getCookie().isSecure())
			.sameSite(jwtProperties.getCookie().getSameSite())
			.build();
	}

	public static ResponseCookie expireRefreshTokenCookie() {
		return ResponseCookie.from(REFRESH_TOKEN_COOKIE, "")
			.httpOnly(true)
			.path("/")
			.maxAge(0)
			.build();
	}
}
