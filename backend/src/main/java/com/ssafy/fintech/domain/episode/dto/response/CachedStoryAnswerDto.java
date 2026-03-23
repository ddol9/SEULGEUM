package com.ssafy.fintech.domain.episode.dto.response;

import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.enums.ReportCategory;

/**
 * Redis Write-Behind 캐시에서 읽어온 스토리 선택 데이터.
 * 세이브 포인트 시 DB에 일괄 반영되는 단위.
 */
public record CachedStoryAnswerDto(
	UUID episodeId,
	UUID choiceId,
	Integer balanceDelta,
	ReportCategory reportCategory,
	String episodeKey,
	String description) {
}
