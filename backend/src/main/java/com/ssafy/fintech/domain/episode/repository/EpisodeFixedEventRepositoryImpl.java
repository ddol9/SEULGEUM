package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.episode.entity.EpisodeFixedEvent;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class EpisodeFixedEventRepositoryImpl implements EpisodeFixedEventRepository {

	private final EpisodeFixedEventJpaRepository jpaRepository;

	@Override
	public List<EpisodeFixedEvent> findByEpisodeIdIn(List<UUID> episodeIds) {
		return jpaRepository.findByEpisodeIdIn(episodeIds);
	}
}
