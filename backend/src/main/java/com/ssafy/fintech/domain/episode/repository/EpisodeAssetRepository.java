package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.EpisodeAsset;

public interface EpisodeAssetRepository {

	List<EpisodeAsset> findByEpisodeIdOrderBySceneOrder(UUID episodeId);

	List<EpisodeAsset> findByEpisodeId(UUID episodeId);
}
