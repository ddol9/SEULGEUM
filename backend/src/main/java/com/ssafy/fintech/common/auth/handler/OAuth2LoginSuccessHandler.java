package com.ssafy.fintech.common.auth.handler;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.ssafy.fintech.common.auth.config.JwtProperties;
import com.ssafy.fintech.common.auth.model.CustomOAuth2User;
import com.ssafy.fintech.common.auth.util.HttpCookieOAuth2AuthorizationRequestRepository;
import com.ssafy.fintech.common.auth.util.JwtProvider;
import com.ssafy.fintech.common.config.AppProperties;
import com.ssafy.fintech.domain.auth.repository.AuthRedisRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

	private final JwtProvider jwtProvider;
	private final JwtProperties jwtProperties;
	private final AppProperties appProperties;
	private final AuthRedisRepository authRedisRepository;
	private final HttpCookieOAuth2AuthorizationRequestRepository cookieAuthorizationRequestRepository;

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
		Authentication authentication) throws IOException {
		CustomOAuth2User oAuth2User = (CustomOAuth2User)authentication.getPrincipal();
		String memberId = oAuth2User.getMemberId().toString();

		String refreshToken = jwtProvider.generateRefreshToken(oAuth2User.getMemberId());
		authRedisRepository.saveRefreshToken(memberId, refreshToken, jwtProperties.getRefresh().getExpiration());

		String authCode = UUID.randomUUID().toString();
		authRedisRepository.saveAuthCode(authCode, memberId);

		String baseUrl = resolveRedirectBaseUrl(request, response);

		String redirectUrl = UriComponentsBuilder.fromUriString(baseUrl)
			.path("/auth/callback/google")
			.queryParam("code", authCode)
			.build()
			.toUriString();

		getRedirectStrategy().sendRedirect(request, response, redirectUrl);
	}

	private String resolveRedirectBaseUrl(HttpServletRequest request, HttpServletResponse response) {
		List<String> allowedOrigins = appProperties.getCors().getAllowedOrigins();

		return cookieAuthorizationRequestRepository.getRedirectOrigin(request)
			.filter(allowedOrigins::contains)
			.map(origin -> {
				cookieAuthorizationRequestRepository.deleteRedirectOriginCookie(response);
				return origin;
			})
			.orElse(appProperties.getFrontendUrl());
	}
}
