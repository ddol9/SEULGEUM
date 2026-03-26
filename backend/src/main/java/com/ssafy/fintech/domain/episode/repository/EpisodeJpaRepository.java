package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.episode.entity.Episode;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;

interface EpisodeJpaRepository extends JpaRepository<Episode, UUID> {

	List<Episode> findByMonthAndWeek(int month, int week);

	Optional<Episode> findByMonthAndWeekAndEpisodeType(int month, int week, EpisodeType episodeType);
}
