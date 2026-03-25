package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ssafy.fintech.domain.episode.entity.SeminarSlideItem;

interface SeminarSlideItemJpaRepository extends JpaRepository<SeminarSlideItem, UUID> {

	@Query("SELECT si FROM SeminarSlideItem si WHERE si.slidePoint.id IN :slidePointIds ORDER BY si.displayOrder ASC")
	List<SeminarSlideItem> findBySlidePointIdIn(@Param("slidePointIds")
	List<UUID> slidePointIds);
}
