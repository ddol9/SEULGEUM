package com.ssafy.fintech.domain.report.entity;

import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import com.ssafy.fintech.common.entity.BaseEntity;
import com.ssafy.fintech.domain.report.entity.enums.EndingGrade;
import com.ssafy.fintech.domain.report.entity.enums.ReportStatus;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "diagnosis_reports", uniqueConstraints = {
	@UniqueConstraint(name = "uk_diagnosis_reports_session", columnNames = "session_id")
})
public class DiagnosisReport extends BaseEntity {

	@Id
	@GeneratedValue
	@UuidGenerator
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
	private UUID id;

	@Column(name = "session_id", nullable = false, columnDefinition = "BINARY(16)")
	@JdbcTypeCode(SqlTypes.BINARY)
	private UUID sessionId;

	@Enumerated(EnumType.STRING)
	@Column(name = "ending_grade", nullable = false)
	private EndingGrade endingGrade;

	@Column(name = "final_balance", nullable = false)
	private int finalBalance;

	@Column(name = "impulse_count", nullable = false)
	private int impulseCount;

	@Column(name = "fraud_count", nullable = false)
	private int fraudCount;

	@Column(name = "financial_behavior_count", nullable = false)
	private int financialBehaviorCount;

	@Column(name = "fin_know_feedback", columnDefinition = "TEXT")
	private String finKnowFeedback;

	@Column(name = "fin_act_feedback", columnDefinition = "TEXT")
	private String finActFeedback;

	@Column(name = "fin_impulse_feedback", columnDefinition = "TEXT")
	private String finImpulseFeedback;

	@Column(name = "fin_cheat_feedback", columnDefinition = "TEXT")
	private String finCheatFeedback;

	@Column(name = "fin_all_feedback", columnDefinition = "TEXT")
	private String finAllFeedback;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false)
	private ReportStatus status = ReportStatus.PENDING;

	@Builder
	private DiagnosisReport(
		UUID sessionId,
		EndingGrade endingGrade,
		int finalBalance,
		int impulseCount,
		int fraudCount,
		int financialBehaviorCount,
		String finKnowFeedback,
		String finActFeedback,
		String finImpulseFeedback,
		String finCheatFeedback,
		String finAllFeedback) {
		this.sessionId = Objects.requireNonNull(sessionId, "sessionId must not be null");
		this.endingGrade = Objects.requireNonNull(endingGrade, "endingGrade must not be null");
		this.finalBalance = finalBalance;
		this.impulseCount = validateCount(impulseCount, "impulseCount");
		this.fraudCount = validateCount(fraudCount, "fraudCount");
		this.financialBehaviorCount = validateCount(financialBehaviorCount, "financialBehaviorCount");
		this.finKnowFeedback = normalizeOptionalText(finKnowFeedback);
		this.finActFeedback = normalizeOptionalText(finActFeedback);
		this.finImpulseFeedback = normalizeOptionalText(finImpulseFeedback);
		this.finCheatFeedback = normalizeOptionalText(finCheatFeedback);
		this.finAllFeedback = normalizeOptionalText(finAllFeedback);
		this.status = ReportStatus.PENDING;
	}

	public void changeFeedback(
		String finKnowFeedback,
		String finActFeedback,
		String finImpulseFeedback,
		String finCheatFeedback,
		String finAllFeedback) {
		this.finKnowFeedback = normalizeOptionalText(finKnowFeedback);
		this.finActFeedback = normalizeOptionalText(finActFeedback);
		this.finImpulseFeedback = normalizeOptionalText(finImpulseFeedback);
		this.finCheatFeedback = normalizeOptionalText(finCheatFeedback);
		this.finAllFeedback = normalizeOptionalText(finAllFeedback);
		this.status = ReportStatus.COMPLETED;
	}

	public void resetToPending() {
		this.status = ReportStatus.PENDING;
		this.finKnowFeedback = null;
		this.finActFeedback = null;
		this.finImpulseFeedback = null;
		this.finCheatFeedback = null;
		this.finAllFeedback = null;
	}

	public void markFailed() {
		if (this.status == ReportStatus.COMPLETED) {
			return;
		}
		this.status = ReportStatus.FAILED;
	}

	public void markFailedAiError() {
		if (this.status == ReportStatus.COMPLETED) {
			return;
		}
		this.status = ReportStatus.FAILED_AI_ERROR;
	}

	public void markFailedDataError() {
		if (this.status == ReportStatus.COMPLETED) {
			return;
		}
		this.status = ReportStatus.FAILED_DATA_ERROR;
	}

	public boolean isCompleted() {
		return this.status == ReportStatus.COMPLETED;
	}

	public boolean isPending() {
		return this.status == ReportStatus.PENDING;
	}

	public boolean isFailed() {
		return this.status == ReportStatus.FAILED
			|| this.status == ReportStatus.FAILED_AI_ERROR
			|| this.status == ReportStatus.FAILED_DATA_ERROR;
	}

	public boolean isReadable() {
		return isCompleted()
			&& hasText(finKnowFeedback)
			&& hasText(finActFeedback)
			&& hasText(finImpulseFeedback)
			&& hasText(finCheatFeedback)
			&& hasText(finAllFeedback);
	}

	private static int validateCount(int value, String fieldName) {
		if (value < 0) {
			throw new IllegalArgumentException(fieldName + " must not be negative");
		}
		return value;
	}

	private static String normalizeOptionalText(String value) {
		if (value == null) {
			return null;
		}

		String normalized = value.trim();
		return normalized.isEmpty() ? null : normalized;
	}

	private static boolean hasText(String value) {
		return value != null && !value.isBlank();
	}
}
