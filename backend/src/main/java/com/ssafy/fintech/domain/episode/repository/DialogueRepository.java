package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.Dialogue;

public interface DialogueRepository {

	List<Dialogue> findByEpisodeAssetIdOrderByOrderIndex(UUID episodeAssetId);

	List<Dialogue> findByEpisodeAssetIdInOrderByOrderIndex(List<UUID> episodeAssetIds);
}
