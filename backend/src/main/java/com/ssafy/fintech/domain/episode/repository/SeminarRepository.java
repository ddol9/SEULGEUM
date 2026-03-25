package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.Seminar;
import com.ssafy.fintech.domain.episode.entity.SeminarSection;
import com.ssafy.fintech.domain.episode.entity.SeminarSlideItem;
import com.ssafy.fintech.domain.episode.entity.SeminarSlidePoint;

public interface SeminarRepository {

	Optional<Seminar> findByEpisodeId(UUID episodeId);

	List<SeminarSection> findSectionsByEpisodeId(UUID episodeId);

	List<SeminarSlidePoint> findSlidePointsBySectionIds(List<UUID> sectionIds);

	List<SeminarSlideItem> findSlideItemsBySlidePointIds(List<UUID> slidePointIds);
}
