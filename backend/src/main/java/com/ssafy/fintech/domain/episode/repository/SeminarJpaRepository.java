package com.ssafy.fintech.domain.episode.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.episode.entity.Seminar;

interface SeminarJpaRepository extends JpaRepository<Seminar, UUID> {}
