package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ssafy.fintech.domain.episode.entity.SeminarSlidePoint;

interface SeminarSlidePointJpaRepository extends JpaRepository<SeminarSlidePoint, UUID> {

	@Query("SELECT sp FROM SeminarSlidePoint sp WHERE sp.section.id IN :sectionIds ORDER BY sp.displayOrder ASC")
	List<SeminarSlidePoint> findBySectionIdIn(@Param("sectionIds")
	List<UUID> sectionIds);
}
