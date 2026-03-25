package com.ssafy.fintech.domain.report.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class DiagnosisReportRepositoryImpl implements DiagnosisReportRepository {

	private final DiagnosisReportJpaRepository jpaRepository;

	@Override
	public DiagnosisReport save(DiagnosisReport diagnosisReport) {
		return jpaRepository.save(diagnosisReport);
	}

	@Override
	public Optional<DiagnosisReport> findBySessionId(UUID sessionId) {
		return jpaRepository.findBySessionId(sessionId);
	}
}
