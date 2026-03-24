package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.episode.entity.Episode;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class EpisodeRepositoryImpl implements EpisodeRepository {

	private final EpisodeJpaRepository episodeJpaRepository;

	@Override
	public Optional<Episode> findById(UUID id) {
		return episodeJpaRepository.findById(id);
	}

	@Override
	public List<Episode> findByMonthAndWeek(int month, int week) {
		return episodeJpaRepository.findByMonthAndWeek(month, week);
	}
}
