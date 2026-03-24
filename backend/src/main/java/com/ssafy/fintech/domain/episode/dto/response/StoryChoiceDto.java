package com.ssafy.fintech.domain.episode.dto.response;

import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.StoryChoiceOption;

public record StoryChoiceDto(UUID choiceId, String displayCost, String description) {

	public static StoryChoiceDto from(StoryChoiceOption option) {
		return new StoryChoiceDto(option.getId(), option.getDisplayCost(), option.getDescription());
	}
}
