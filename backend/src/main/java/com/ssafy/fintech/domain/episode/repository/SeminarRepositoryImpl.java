package com.ssafy.fintech.domain.episode.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.episode.entity.Seminar;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class SeminarRepositoryImpl implements SeminarRepository {

	private final SeminarJpaRepository jpaRepository;

	@Override
	public Optional<Seminar> findByEpisodeId(UUID episodeId) {
		return jpaRepository.findById(episodeId);
	}
}
