package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.episode.entity.Dialogue;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class DialogueRepositoryImpl implements DialogueRepository {

	private final DialogueJpaRepository jpaRepository;

	@Override
	public List<Dialogue> findByEpisodeAssetIdOrderByOrderIndex(UUID episodeAssetId) {
		return jpaRepository.findByEpisodeAssetIdOrderByOrderIndex(episodeAssetId);
	}

	@Override
	public List<Dialogue> findByEpisodeAssetIdInOrderByOrderIndex(List<UUID> episodeAssetIds) {
		return jpaRepository.findByEpisodeAssetIdInOrderByOrderIndex(episodeAssetIds);
	}
}
