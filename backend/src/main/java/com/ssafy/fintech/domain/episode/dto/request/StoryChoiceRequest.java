package com.ssafy.fintech.domain.episode.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record StoryChoiceRequest(
	@NotNull(message = "선택지 ID는 필수입니다.")
	UUID choiceId) {
}
