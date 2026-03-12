package com.ssafy.fintech.domain.episode.entity;

import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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
@Table(
    name = "episodes",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_episodes_episode_month_episode_week",
            columnNames = {"episode_month", "episode_week"}
        )
    }
)
public class Episode {

    @Id
    @GeneratedValue
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "episode_month", nullable = false)
    private int month;

    @Column(name = "episode_week", nullable = false)
    private int week;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "episode_type", nullable = false, length = 20)
    private EpisodeType episodeType;

    @Builder
    private Episode(int month, int week, String title, EpisodeType episodeType) {
        this.month = validateMonth(month);
        this.week = validateWeek(week);
        this.title = requireText(title, "title");
        this.episodeType = episodeType == null ? EpisodeType.STORY : episodeType;
    }

    public void changeTitle(String title) {
        this.title = requireText(title, "title");
    }

    public void changeEpisodeType(EpisodeType episodeType) {
        if (episodeType == null) {
            throw new IllegalArgumentException("episodeType must not be null");
        }
        this.episodeType = episodeType;
    }

    private static int validateMonth(int month) {
        if (month < 1 || month > 6) {
            throw new IllegalArgumentException("month must be between 1 and 6");
        }
        return month;
    }

    private static int validateWeek(int week) {
        if (week < 0 || week > 4) {
            throw new IllegalArgumentException("week must be between 0 and 4");
        }
        return week;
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
