package com.ssafy.fintech.domain.report.dto.queue;

public record StoryChoicePayload(
	String episodeKey,
	String episodeTitle,
	String selectedOption,
	String description,
	int balanceDelta,
	String reportCategory) {
}
