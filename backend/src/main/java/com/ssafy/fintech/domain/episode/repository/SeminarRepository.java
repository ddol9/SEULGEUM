package com.ssafy.fintech.domain.episode.repository;

import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.Seminar;

public interface SeminarRepository {

	Optional<Seminar> findByEpisodeId(UUID episodeId);
}
