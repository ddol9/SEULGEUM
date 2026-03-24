package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.episode.entity.EpisodeAsset;

interface EpisodeAssetJpaRepository extends JpaRepository<EpisodeAsset, UUID> {

	List<EpisodeAsset> findByEpisodeIdOrderBySceneOrder(UUID episodeId);
}
