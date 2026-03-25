package com.ssafy.fintech.domain.episode.dto.response;

import java.util.List;
import java.util.UUID;

public record SeminarEpisodeResult(UUID episodeId, String seminarTitle, String summary,
	List<SeminarSectionResponse> sections) {
}
