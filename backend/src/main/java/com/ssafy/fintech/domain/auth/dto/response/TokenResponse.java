package com.ssafy.fintech.domain.auth.dto.response;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

public record TokenResponse(
	String accessToken,
	UUID memberId,
	String name,
	String email,
	boolean hasActiveSession,
	@JsonIgnore
	String refreshToken) {
}
