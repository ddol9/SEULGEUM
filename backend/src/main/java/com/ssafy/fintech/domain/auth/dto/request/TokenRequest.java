package com.ssafy.fintech.domain.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record TokenRequest(
	@NotBlank
	String code) {
}
