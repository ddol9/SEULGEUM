package com.ssafy.fintech.domain.report.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;

public interface DiagnosisReportRepository {

	DiagnosisReport save(DiagnosisReport diagnosisReport);

	Optional<DiagnosisReport> findById(UUID reportId);

	Optional<DiagnosisReport> findBySessionId(UUID sessionId);

	List<DiagnosisReport> findAllCompletedByMemberIdOrderByCreatedAtDesc(UUID memberId);

	List<DiagnosisReport> findAllVisibleByMemberIdOrderByCreatedAtDesc(UUID memberId);
}
