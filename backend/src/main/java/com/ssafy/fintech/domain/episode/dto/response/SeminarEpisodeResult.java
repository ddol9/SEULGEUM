package com.ssafy.fintech.domain.episode.dto.response;

import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.Seminar;

public record SeminarEpisodeResult(UUID episodeId, String seminarTitle, String summary, String content) {

	public static SeminarEpisodeResult from(Seminar seminar) {
		return new SeminarEpisodeResult(
			seminar.getEpisodeId(),
			seminar.getSeminarTitle(),
			seminar.getSummary(),
			seminar.getContent());
	}
}
