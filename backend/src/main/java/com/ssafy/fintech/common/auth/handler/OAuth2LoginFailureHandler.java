package com.ssafy.fintech.common.auth.handler;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.ssafy.fintech.common.config.AppProperties;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2LoginFailureHandler extends SimpleUrlAuthenticationFailureHandler {

	private final AppProperties appProperties;

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
		AuthenticationException exception) throws IOException {
		log.warn("OAuth2 로그인 실패: {}", exception.getMessage());
		String redirectUrl = appProperties.getFrontendUrl() + "/auth/callback/google?error=LOGIN_FAILED";
		getRedirectStrategy().sendRedirect(request, response, redirectUrl);
	}
}
