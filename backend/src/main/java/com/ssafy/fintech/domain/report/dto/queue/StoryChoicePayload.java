package com.ssafy.fintech.domain.report.dto.queue;

public record StoryChoicePayload(
	int month,
	int week,
	String episodeKey,
	String episodeTitle,
	String choiceDescription,
	String reportCategory) {
}
