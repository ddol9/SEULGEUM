package com.ssafy.fintech.domain.episode.dto.response;

import java.util.List;
import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.SeminarSlidePoint;

public record SeminarSlidePointResponse(
	UUID id,
	int displayOrder,
	String header,
	String description,
	List<SeminarSlideItemResponse> slideItems) {
	public static SeminarSlidePointResponse from(SeminarSlidePoint slidePoint,
		List<SeminarSlideItemResponse> slideItems) {
		return new SeminarSlidePointResponse(
			slidePoint.getId(),
			slidePoint.getDisplayOrder(),
			slidePoint.getHeader(),
			slidePoint.getDescription(),
			slideItems);
	}
}
