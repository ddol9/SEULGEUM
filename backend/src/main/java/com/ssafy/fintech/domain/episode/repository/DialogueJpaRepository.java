package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.episode.entity.Dialogue;

interface DialogueJpaRepository extends JpaRepository<Dialogue, UUID> {

	List<Dialogue> findByEpisodeAssetIdOrderByOrderIndex(UUID episodeAssetId);

	List<Dialogue> findByEpisodeAssetIdInOrderByOrderIndex(List<UUID> episodeAssetIds);
}
