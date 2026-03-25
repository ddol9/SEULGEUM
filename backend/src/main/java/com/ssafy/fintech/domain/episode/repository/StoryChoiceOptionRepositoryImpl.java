package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.episode.entity.StoryChoiceOption;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class StoryChoiceOptionRepositoryImpl implements StoryChoiceOptionRepository {

	private final StoryChoiceOptionJpaRepository jpaRepository;

	@Override
	public Optional<StoryChoiceOption> findById(UUID id) {
		return jpaRepository.findById(id);
	}

	@Override
	public Optional<StoryChoiceOption> findByIdAndEpisodeId(UUID id, UUID episodeId) {
		return jpaRepository.findByIdAndEpisodeId(id, episodeId);
	}

	@Override
	public List<StoryChoiceOption> findByEpisodeId(UUID episodeId) {
		return jpaRepository.findByEpisodeIdOrderByOptionLabel(episodeId);
	}

	@Override
	public List<StoryChoiceOption> findAllById(List<UUID> ids) {
		return jpaRepository.findAllById(ids);
	}
}
