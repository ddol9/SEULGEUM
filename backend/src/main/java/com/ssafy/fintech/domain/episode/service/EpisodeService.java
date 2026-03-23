package com.ssafy.fintech.domain.episode.service;

import java.util.UUID;

import com.ssafy.fintech.domain.episode.dto.request.StoryChoiceRequest;
import com.ssafy.fintech.domain.episode.dto.response.ChoiceResultResponse;

public interface EpisodeService {

	/**
	 * 스토리 에피소드 선택지를 처리한다.
	 *
	 * Write-Behind 패턴: DB 쓰기 없이 Redis에만 저장.
	 * 실제 DB 반영은 세이브 포인트(POST /sessions/{id}/save-point) 호출 시 일괄 처리된다.
	 */
	ChoiceResultResponse chooseStory(UUID memberId, UUID sessionId, UUID episodeId, StoryChoiceRequest request);
}
