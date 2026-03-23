package com.ssafy.fintech.common.auth.filter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.fintech.common.auth.util.JwtProvider;
import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.common.exception.ErrorResponse;
import com.ssafy.fintech.common.exception.value.ErrorCode;
import com.ssafy.fintech.domain.auth.repository.AuthRedisRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtProvider jwtProvider;
	private final ObjectMapper objectMapper;
	private final AuthRedisRepository authRedisRepository;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
		FilterChain filterChain) throws ServletException, IOException {
		String token = resolveToken(request);

		if (token != null) {
			try {
				if (authRedisRepository.isBlacklisted(token)) {
					writeErrorResponse(response, ErrorResponse.of(ErrorCode.TOKEN_BLACKLISTED, List.of()));
					return;
				}
				UUID memberId = jwtProvider.extractMemberId(token);
				UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
					memberId, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
				SecurityContextHolder.getContext().setAuthentication(authentication);
			} catch (BusinessException e) {
				writeErrorResponse(response, ErrorResponse.of(e.getErrorCode(), List.of()));
				return;
			}
		}

		filterChain.doFilter(request, response);
	}

	private String resolveToken(HttpServletRequest request) {
		String bearerToken = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
			return bearerToken.substring(7);
		}
		return null;
	}

	private void writeErrorResponse(HttpServletResponse response, ErrorResponse errorResponse) throws IOException {
		response.setStatus(errorResponse.status());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
	}
}
