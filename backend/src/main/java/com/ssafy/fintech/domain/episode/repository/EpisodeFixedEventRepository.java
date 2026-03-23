package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.EpisodeFixedEvent;

public interface EpisodeFixedEventRepository {

	List<EpisodeFixedEvent> findByEpisodeIdIn(List<UUID> episodeIds);
}
