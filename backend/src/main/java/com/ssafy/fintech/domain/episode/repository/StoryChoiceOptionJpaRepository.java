package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.episode.entity.StoryChoiceOption;

interface StoryChoiceOptionJpaRepository extends JpaRepository<StoryChoiceOption, UUID> {

	Optional<StoryChoiceOption> findByIdAndEpisodeId(UUID id, UUID episodeId);

	List<StoryChoiceOption> findByEpisodeIdOrderByOptionLabel(UUID episodeId);
}
