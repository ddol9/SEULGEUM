package com.ssafy.fintech.domain.episode.dto.response;

import java.util.List;
import java.util.UUID;

public record QuizEpisodeResult(UUID episodeId, String title, List<QuizQuestionDto> questions) {
}
