package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.StoryChoiceOption;

public interface StoryChoiceOptionRepository {

	Optional<StoryChoiceOption> findById(UUID id);

	Optional<StoryChoiceOption> findByIdAndEpisodeId(UUID id, UUID episodeId);

	List<StoryChoiceOption> findByEpisodeId(UUID episodeId);

	List<StoryChoiceOption> findAllById(List<UUID> ids);
}
