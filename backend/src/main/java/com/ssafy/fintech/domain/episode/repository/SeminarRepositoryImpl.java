package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.episode.entity.Seminar;
import com.ssafy.fintech.domain.episode.entity.SeminarSection;
import com.ssafy.fintech.domain.episode.entity.SeminarSlideItem;
import com.ssafy.fintech.domain.episode.entity.SeminarSlidePoint;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class SeminarRepositoryImpl implements SeminarRepository {

	private final SeminarJpaRepository seminarJpaRepository;
	private final SeminarSectionJpaRepository seminarSectionJpaRepository;
	private final SeminarSlidePointJpaRepository seminarSlidePointJpaRepository;
	private final SeminarSlideItemJpaRepository seminarSlideItemJpaRepository;

	@Override
	public Optional<Seminar> findByEpisodeId(UUID episodeId) {
		return seminarJpaRepository.findById(episodeId);
	}

	@Override
	public List<SeminarSection> findSectionsByEpisodeId(UUID episodeId) {
		return seminarSectionJpaRepository.findBySeminarEpisodeId(episodeId);
	}

	@Override
	public List<SeminarSlidePoint> findSlidePointsBySectionIds(List<UUID> sectionIds) {
		return seminarSlidePointJpaRepository.findBySectionIdIn(sectionIds);
	}

	@Override
	public List<SeminarSlideItem> findSlideItemsBySlidePointIds(List<UUID> slidePointIds) {
		return seminarSlideItemJpaRepository.findBySlidePointIdIn(slidePointIds);
	}
}
