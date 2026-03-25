package com.ssafy.fintech.domain.report.repository;

import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;

public interface DiagnosisReportRepository {

	DiagnosisReport save(DiagnosisReport diagnosisReport);

	Optional<DiagnosisReport> findBySessionId(UUID sessionId);
}
