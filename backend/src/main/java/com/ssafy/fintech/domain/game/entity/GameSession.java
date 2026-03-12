package com.ssafy.fintech.domain.game.entity;

import com.ssafy.fintech.common.entity.BaseEntity;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;
import com.ssafy.fintech.domain.game.entity.enums.Gender;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "game_sessions")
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

    @Column(
        name = "member_id",
        nullable = false,
        columnDefinition = "BINARY(16) REFERENCES members(id) ON DELETE CASCADE"
    )
    @JdbcTypeCode(SqlTypes.BINARY)
    private UUID memberId;

    @Column(name = "nickname")
    private String nickname;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 20)
    private Gender gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private GameSessionStatus status;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @Column(name = "current_month", nullable = false)
    private int currentMonth;

    @Column(name = "current_week", nullable = false)
    private int currentWeek;

    @Column(name = "balance", nullable = false)
    private int balance;

    @Builder
    private GameSession(UUID memberId, String nickname, Gender gender) {
        this.memberId = Objects.requireNonNull(memberId, "memberId must not be null");
        this.nickname = normalizeOptionalText(nickname);
        this.gender = Objects.requireNonNull(gender, "gender must not be null");
        this.status = GameSessionStatus.IN_PROGRESS;
        this.isActive = true;
        this.currentMonth = INITIAL_MONTH;
        this.currentWeek = INITIAL_WEEK;
        this.balance = INITIAL_BALANCE;
    }

    public static GameSession start(UUID memberId, String nickname, Gender gender) {
        return new GameSession(memberId, nickname, gender);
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
            throw new IllegalStateException("game session is already completed");
        }
        this.status = GameSessionStatus.COMPLETED;
        this.isActive = false;
    }

    public void markActive() {
        if (this.status == GameSessionStatus.COMPLETED) {
            throw new IllegalStateException("completed session cannot be active");
        }
        this.isActive = true;
    }

    public void markInactive() {
        this.isActive = false;
    }

    private static String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private static void validateMonth(int month) {
        if (month < 1 || month > 6) {
            throw new IllegalArgumentException("month must be between 1 and 6");
        }
    }

    private static void validateWeek(int week) {
        if (week < 0 || week > 4) {
            throw new IllegalArgumentException("week must be between 0 and 4");
        }
    }
}
