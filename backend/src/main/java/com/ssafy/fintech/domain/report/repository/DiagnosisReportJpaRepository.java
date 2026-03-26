package com.ssafy.fintech.domain.report.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ssafy.fintech.domain.report.entity.DiagnosisReport;
import com.ssafy.fintech.domain.report.entity.enums.ReportStatus;

interface DiagnosisReportJpaRepository extends JpaRepository<DiagnosisReport, UUID> {

	Optional<DiagnosisReport> findBySessionId(UUID sessionId);

	@Query("""
		select r
		from DiagnosisReport r
		join GameSession s on s.id = r.sessionId
		where s.memberId = :memberId
		  and r.status = :status
		order by r.createdAt desc
		""")
	List<DiagnosisReport> findAllByMemberIdAndStatusOrderByCreatedAtDesc(UUID memberId, ReportStatus status);

	@Query("""
		select r
		from DiagnosisReport r
		join GameSession s on s.id = r.sessionId
		where s.memberId = :memberId
		  and r.status != :excludedStatus
		order by r.createdAt desc
		""")
	List<DiagnosisReport> findAllByMemberIdAndStatusNotOrderByCreatedAtDesc(UUID memberId, ReportStatus excludedStatus);
}
