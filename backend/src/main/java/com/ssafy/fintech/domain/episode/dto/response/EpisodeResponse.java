package com.ssafy.fintech.domain.episode.dto.response;

import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;

public record EpisodeResponse(EpisodeType type, Object result) {
}
