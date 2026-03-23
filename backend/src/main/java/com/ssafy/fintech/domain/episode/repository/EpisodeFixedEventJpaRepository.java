package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.episode.entity.EpisodeFixedEvent;

interface EpisodeFixedEventJpaRepository extends JpaRepository<EpisodeFixedEvent, UUID> {

	List<EpisodeFixedEvent> findByEpisodeIdIn(List<UUID> episodeIds);
}
