package com.ssafy.fintech.domain.episode.entity;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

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
import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "episodes", uniqueConstraints = {
	@UniqueConstraint(name = "uq_episodes_month_week_type", columnNames = {"episode_month", "episode_week",
		"episode_type"})
})
public class Episode extends BaseEntity {

	@Id
	@GeneratedValue
	@UuidGenerator
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
	private UUID id;

	@Column(name = "episode_key", nullable = false, length = 100)
	private String episodeKey;

	@Column(name = "episode_month", nullable = false, columnDefinition = "TINYINT")
	private int month;

	@Column(name = "episode_week", nullable = false, columnDefinition = "TINYINT")
	private int week;

	@Column(name = "title", nullable = false, length = 100)
	private String title;

	@Enumerated(EnumType.STRING)
	@Column(name = "episode_type", nullable = false, length = 20)
	private EpisodeType episodeType;

	@Builder
	private Episode(String episodeKey, int month, int week, String title, EpisodeType episodeType) {
		this.episodeKey = requireText(episodeKey, "episodeKey");
		this.month = validateMonth(month);
		this.week = validateWeek(week);
		this.title = requireText(title, "title");
		this.episodeType = requireEpisodeType(episodeType);
	}

	public void changeEpisodeKey(String episodeKey) {
		this.episodeKey = requireText(episodeKey, "episodeKey");
	}

	public void changeTitle(String title) {
		this.title = requireText(title, "title");
	}

	public void changeEpisodeType(EpisodeType episodeType) {
		this.episodeType = requireEpisodeType(episodeType);
	}

	private static int validateMonth(int month) {
		if (month < 1 || month > 6) {
			throw new BusinessException(INVALID_EPISODE_MONTH);
		}
		return month;
	}

	private static int validateWeek(int week) {
		if (week < 0 || week > 4) {
			throw new BusinessException(INVALID_EPISODE_WEEK);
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

	private static EpisodeType requireEpisodeType(EpisodeType episodeType) {
		if (episodeType == null) {
			throw new BusinessException(INVALID_EPISODE_TYPE);
		}
		return episodeType;
	}
}
