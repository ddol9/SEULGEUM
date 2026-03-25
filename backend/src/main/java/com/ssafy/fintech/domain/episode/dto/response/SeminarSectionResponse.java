package com.ssafy.fintech.domain.episode.dto.response;

import java.util.List;
import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.SeminarSection;

public record SeminarSectionResponse(
	UUID id,
	int displayOrder,
	String title,
	List<SeminarSlidePointResponse> slidePoints) {
	public static SeminarSectionResponse from(SeminarSection section, List<SeminarSlidePointResponse> slidePoints) {
		return new SeminarSectionResponse(
			section.getId(),
			section.getDisplayOrder(),
			section.getTitle(),
			slidePoints);
	}
}
