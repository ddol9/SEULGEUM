package com.ssafy.fintech.domain.game.entity;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import com.ssafy.fintech.common.entity.BaseEntity;
import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;
import com.ssafy.fintech.domain.game.entity.enums.Gender;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "game_sessions", indexes = {
	@Index(name = "idx_game_sessions_member", columnList = "member_id")
})
public class GameSession extends BaseEntity {

	private static final int INITIAL_MONTH = 1;
	private static final int INITIAL_WEEK = 0;
	private static final int INITIAL_BALANCE = 500000;

	@Id
	@GeneratedValue
	@UuidGenerator
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
	private UUID id;

	@Column(name = "member_id", nullable = false, columnDefinition = "BINARY(16)")
	@JdbcTypeCode(SqlTypes.BINARY)
	private UUID memberId;

	@Column(name = "nickname", nullable = false, length = 100)
	private String nickname;

	@Enumerated(EnumType.STRING)
	@Column(name = "gender", nullable = false, length = 20)
	private Gender gender;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private GameSessionStatus status;

	@Column(name = "current_month", nullable = false, columnDefinition = "TINYINT")
	private int currentMonth;

	@Column(name = "current_week", nullable = false, columnDefinition = "TINYINT")
	private int currentWeek;

	@Column(name = "balance", nullable = false)
	private int balance;

	@Builder
	private GameSession(UUID memberId, String nickname, Gender gender) {
		this.memberId = Objects.requireNonNull(memberId, "memberId must not be null");
		this.nickname = requireText(nickname, "nickname");
		this.gender = Objects.requireNonNull(gender, "gender must not be null");
		this.status = GameSessionStatus.IN_PROGRESS;
		this.currentMonth = INITIAL_MONTH;
		this.currentWeek = INITIAL_WEEK;
		this.balance = INITIAL_BALANCE;
	}

	public void advanceTo(int month, int week) {
		validateMonth(month);
		validateWeek(week);
		this.currentMonth = month;
		this.currentWeek = week;
	}

	public void applyBalanceDelta(int delta) {
		this.balance += delta;
	}

	public void complete() {
		if (this.status == GameSessionStatus.COMPLETED) {
			throw new BusinessException(SESSION_ALREADY_COMPLETED);
		}
		if (this.status == GameSessionStatus.ABANDONED) {
			throw new BusinessException(INVALID_SESSION_STATUS_TRANSITION);
		}
		this.status = GameSessionStatus.COMPLETED;
	}

	public void abandon() {
		if (this.status == GameSessionStatus.ABANDONED) {
			throw new BusinessException(SESSION_ALREADY_ABANDONED);
		}
		if (this.status == GameSessionStatus.COMPLETED) {
			throw new BusinessException(INVALID_SESSION_STATUS_TRANSITION);
		}
		this.status = GameSessionStatus.ABANDONED;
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
			throw invalidText(fieldName);
		}
		String normalized = value.trim();
		if (normalized.isEmpty()) {
			throw invalidText(fieldName);
		}
		return normalized;
	}

	private static void validateMonth(int month) {
		if (month < 1 || month > 6) {
			throw new BusinessException(INVALID_SESSION_MONTH);
		}
	}

	private static void validateWeek(int week) {
		if (week < 0 || week > 4) {
			throw new BusinessException(INVALID_SESSION_WEEK);
		}
	}

	private static BusinessException invalidText(String fieldName) {
		if ("nickname".equals(fieldName)) {
			return new BusinessException(INVALID_SESSION_NICKNAME);
		}
		throw new IllegalArgumentException(fieldName + " must not be null or blank");
	}
}
