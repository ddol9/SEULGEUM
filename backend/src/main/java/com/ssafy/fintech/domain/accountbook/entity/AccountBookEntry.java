package com.ssafy.fintech.domain.accountbook.entity;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.accountbook.entity.enums.AccountBookEntryType;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "account_book_entries", indexes = {
	@Index(name = "idx_account_entries_session_month_time", columnList = "session_id, month, created_at")
})
public class AccountBookEntry {

	@Id
	@GeneratedValue
	@UuidGenerator
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
	private UUID id;

	@Column(name = "session_id", nullable = false, columnDefinition = "BINARY(16)")
	@JdbcTypeCode(SqlTypes.BINARY)
	private UUID sessionId;

	@Column(name = "episode_id", nullable = false, columnDefinition = "BINARY(16)")
	@JdbcTypeCode(SqlTypes.BINARY)
	private UUID episodeId;

	@Column(name = "month", nullable = false, columnDefinition = "TINYINT")
	private int month;

	@Column(name = "week", nullable = false, columnDefinition = "TINYINT")
	private int week;

	@Enumerated(EnumType.STRING)
	@Column(name = "entry_type", nullable = false, length = 20)
	private AccountBookEntryType entryType;

	@Column(name = "title", nullable = false, length = 100)
	private String title;

	@Column(name = "description", length = 255)
	private String description;

	@Column(name = "amount", nullable = false)
	private int amount;

	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Builder
	private AccountBookEntry(
		UUID sessionId,
		UUID episodeId,
		int month,
		int week,
		AccountBookEntryType entryType,
		String title,
		String description,
		int amount) {
		this.sessionId = Objects.requireNonNull(sessionId, "sessionId must not be null");
		this.episodeId = Objects.requireNonNull(episodeId, "episodeId must not be null");
		this.month = validateMonth(month);
		this.week = validateWeek(week);
		this.entryType = Objects.requireNonNull(entryType, "entryType must not be null");
		this.title = requireText(title, "title");
		this.description = normalizeOptionalText(description);
		this.amount = amount;
	}

	private static int validateMonth(int month) {
		if (month < 1 || month > 6) {
			throw new BusinessException(INVALID_SESSION_MONTH);
		}
		return month;
	}

	private static int validateWeek(int week) {
		if (week < 0 || week > 4) {
			throw new BusinessException(INVALID_SESSION_WEEK);
		}
		return week;
	}

	private static String normalizeOptionalText(String value) {
		if (value == null) {
			return null;
		}
		String normalized = value.trim();
		return normalized.isEmpty() ? null : normalized;
	}

	private static String requireText(String value, String fieldName) {
		if (value == null) {
			throw new IllegalArgumentException(fieldName + " must not be null");
		}
		String normalized = value.trim();
		if (normalized.isEmpty()) {
			throw new IllegalArgumentException(fieldName + " must not be blank");
		}
		return normalized;
	}
}
