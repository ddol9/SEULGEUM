package com.ssafy.fintech.domain.report.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;
import com.ssafy.fintech.domain.report.entity.enums.ReportStatus;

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
	public Optional<DiagnosisReport> findById(UUID reportId) {
		return jpaRepository.findById(reportId);
	}

	@Override
	public Optional<DiagnosisReport> findBySessionId(UUID sessionId) {
		return jpaRepository.findBySessionId(sessionId);
	}

	@Override
	public List<DiagnosisReport> findAllCompletedByMemberIdOrderByCreatedAtDesc(UUID memberId) {
		return jpaRepository.findAllByMemberIdAndStatusOrderByCreatedAtDesc(memberId, ReportStatus.COMPLETED);
	}

	@Override
	public List<DiagnosisReport> findAllVisibleByMemberIdOrderByCreatedAtDesc(UUID memberId) {
		return jpaRepository.findAllByMemberIdAndStatusNotOrderByCreatedAtDesc(memberId, ReportStatus.PENDING);
	}
}
