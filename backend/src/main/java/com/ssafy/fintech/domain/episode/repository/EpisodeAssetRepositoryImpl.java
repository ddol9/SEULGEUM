package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.episode.entity.EpisodeAsset;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class EpisodeAssetRepositoryImpl implements EpisodeAssetRepository {

	private final EpisodeAssetJpaRepository jpaRepository;

	@Override
	public List<EpisodeAsset> findByEpisodeIdOrderBySceneOrder(UUID episodeId) {

		return jpaRepository.findByEpisodeIdOrderBySceneOrder(episodeId);
	}

	@Override
	public List<EpisodeAsset> findByEpisodeId(UUID episodeId) {
		return jpaRepository.findByEpisodeIdOrderBySceneOrder(episodeId);
	}
}
