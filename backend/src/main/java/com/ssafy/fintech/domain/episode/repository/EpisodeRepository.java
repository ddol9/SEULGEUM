package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.Episode;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;

public interface EpisodeRepository {

	Optional<Episode> findById(UUID id);

	List<Episode> findByMonthAndWeek(int month, int week);

	List<Episode> findAllById(List<UUID> ids);

	Optional<Episode> findByMonthAndWeekAndEpisodeType(int month, int week, EpisodeType episodeType);
}
