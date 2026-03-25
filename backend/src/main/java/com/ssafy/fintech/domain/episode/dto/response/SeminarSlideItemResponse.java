package com.ssafy.fintech.domain.episode.dto.response;

import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.SeminarSlideItem;

public record SeminarSlideItemResponse(
	UUID id,
	int displayOrder,
	String content) {
	public static SeminarSlideItemResponse from(SeminarSlideItem item) {
		return new SeminarSlideItemResponse(item.getId(), item.getDisplayOrder(), item.getContent());
	}
}
