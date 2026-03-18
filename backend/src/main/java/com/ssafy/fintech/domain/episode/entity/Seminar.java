package com.ssafy.fintech.domain.episode.entity;

import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.ssafy.fintech.common.entity.BaseEntity;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "seminars")
public class Seminar extends BaseEntity {

	@Id
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "episode_id", nullable = false, columnDefinition = "BINARY(16) REFERENCES episodes(id)")
	private UUID episodeId;

	@Column(name = "seminar_title", nullable = false, length = 100)
	private String seminarTitle;

	@Column(name = "summary", length = 255)
	private String summary;

	@Column(name = "content", nullable = false, columnDefinition = "TEXT")
	private String content;

	@Builder
	private Seminar(UUID episodeId, String seminarTitle, String summary, String content) {
		this.episodeId = Objects.requireNonNull(episodeId, "episodeId must not be null");
		this.seminarTitle = requireText(seminarTitle, "seminarTitle");
		this.summary = normalizeOptionalText(summary);
		this.content = requireText(content, "content");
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

	private static String normalizeOptionalText(String value) {
		if (value == null) {
			return null;
		}
		String normalized = value.trim();
		return normalized.isEmpty() ? null : normalized;
	}
}
