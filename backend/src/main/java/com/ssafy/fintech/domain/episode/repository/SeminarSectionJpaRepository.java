package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ssafy.fintech.domain.episode.entity.SeminarSection;

interface SeminarSectionJpaRepository extends JpaRepository<SeminarSection, UUID> {

	@Query("SELECT s FROM SeminarSection s WHERE s.seminar.episodeId = :episodeId ORDER BY s.displayOrder ASC")
	List<SeminarSection> findBySeminarEpisodeId(@Param("episodeId")
	UUID episodeId);
}
