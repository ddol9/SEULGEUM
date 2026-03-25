package com.ssafy.fintech.domain.report.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;

interface DiagnosisReportJpaRepository extends JpaRepository<DiagnosisReport, UUID> {

	Optional<DiagnosisReport> findBySessionId(UUID sessionId);
}
