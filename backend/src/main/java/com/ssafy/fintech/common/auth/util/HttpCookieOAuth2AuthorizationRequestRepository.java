package com.ssafy.fintech.common.auth.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Base64;
import java.util.Optional;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.stereotype.Component;

@Component
public class HttpCookieOAuth2AuthorizationRequestRepository
	implements AuthorizationRequestRepository<OAuth2AuthorizationRequest> {

	public static final String COOKIE_NAME = "oauth2_auth_request";
	public static final String REDIRECT_ORIGIN_COOKIE = "oauth2_redirect_origin";
	private static final int MAX_AGE_SECONDS = 180;

	@Override
	public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
		return getCookieValue(request, COOKIE_NAME)
			.map(this::deserialize)
			.orElse(null);
	}

	@Override
	public void saveAuthorizationRequest(OAuth2AuthorizationRequest authorizationRequest,
		HttpServletRequest request, HttpServletResponse response) {
		if (authorizationRequest == null) {
			deleteCookie(response, COOKIE_NAME);
			deleteCookie(response, REDIRECT_ORIGIN_COOKIE);
			return;
		}

		Cookie cookie = new Cookie(COOKIE_NAME, serialize(authorizationRequest));
		cookie.setPath("/");
		cookie.setHttpOnly(true);
		cookie.setMaxAge(MAX_AGE_SECONDS);
		response.addCookie(cookie);

		String origin = extractOrigin(request);
		if (origin != null) {
			Cookie originCookie = new Cookie(REDIRECT_ORIGIN_COOKIE, origin);
			originCookie.setPath("/");
			originCookie.setHttpOnly(true);
			originCookie.setMaxAge(MAX_AGE_SECONDS);
			response.addCookie(originCookie);
		}
	}

	@Override
	public OAuth2AuthorizationRequest removeAuthorizationRequest(HttpServletRequest request,
		HttpServletResponse response) {
		OAuth2AuthorizationRequest authRequest = loadAuthorizationRequest(request);
		deleteCookie(response, COOKIE_NAME);
		return authRequest;
	}

	public Optional<String> getRedirectOrigin(HttpServletRequest request) {
		return getCookieValue(request, REDIRECT_ORIGIN_COOKIE);
	}

	public void deleteRedirectOriginCookie(HttpServletResponse response) {
		deleteCookie(response, REDIRECT_ORIGIN_COOKIE);
	}

	private String extractOrigin(HttpServletRequest request) {
		String origin = request.getHeader("Origin");
		if (origin != null) {
			return origin;
		}
		String referer = request.getHeader("Referer");
		if (referer != null) {
			try {
				URI uri = new URI(referer);
				int port = uri.getPort();
				return uri.getScheme() + "://" + uri.getHost() + (port != -1 ? ":" + port : "");
			} catch (URISyntaxException ignored) {
			}
		}
		return null;
	}

	private Optional<String> getCookieValue(HttpServletRequest request, String cookieName) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return Optional.empty();
		}
		return Arrays.stream(cookies)
			.filter(c -> cookieName.equals(c.getName()))
			.map(Cookie::getValue)
			.findFirst();
	}

	private void deleteCookie(HttpServletResponse response, String cookieName) {
		Cookie cookie = new Cookie(cookieName, "");
		cookie.setPath("/");
		cookie.setMaxAge(0);
		response.addCookie(cookie);
	}

	private String serialize(OAuth2AuthorizationRequest object) {
		try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(bos)) {
			oos.writeObject(object);
			return Base64.getUrlEncoder().encodeToString(bos.toByteArray());
		} catch (IOException e) {
			throw new IllegalStateException("OAuth2AuthorizationRequest 직렬화 실패", e);
		}
	}

	private OAuth2AuthorizationRequest deserialize(String base64) {
		try (ObjectInputStream ois = new ObjectInputStream(
			new ByteArrayInputStream(Base64.getUrlDecoder().decode(base64)))) {
			return (OAuth2AuthorizationRequest)ois.readObject();
		} catch (Exception e) {
			return null;
		}
	}
}
