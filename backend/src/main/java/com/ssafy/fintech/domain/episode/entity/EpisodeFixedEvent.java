package com.ssafy.fintech.domain.episode.entity;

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
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeFixedEventType;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "episode_fixed_events", indexes = {
	@Index(name = "idx_fixed_events_episode", columnList = "episode_id")
})
public class EpisodeFixedEvent extends BaseEntity {

	@Id
	@GeneratedValue
	@UuidGenerator
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
	private UUID id;

	@Column(name = "episode_id", nullable = false, columnDefinition = "BINARY(16) REFERENCES episodes(id)")
	@JdbcTypeCode(SqlTypes.BINARY)
	private UUID episodeId;

	@Enumerated(EnumType.STRING)
	@Column(name = "entry_type", nullable = false, length = 20)
	private EpisodeFixedEventType entryType;

	@Column(name = "title", nullable = false, length = 100)
	private String title;

	@Column(name = "description", length = 255)
	private String description;

	@Column(name = "amount", nullable = false)
	private int amount;

	@Column(name = "apply_order", nullable = false, columnDefinition = "TINYINT")
	private int applyOrder;

	@Builder
	private EpisodeFixedEvent(
		UUID episodeId,
		EpisodeFixedEventType entryType,
		String title,
		String description,
		int amount,
		int applyOrder) {
		this.episodeId = Objects.requireNonNull(episodeId, "episodeId must not be null");
		this.entryType = Objects.requireNonNull(entryType, "entryType must not be null");
		this.title = requireText(title, "title");
		this.description = normalizeOptionalText(description);
		this.amount = amount;
		this.applyOrder = validateApplyOrder(applyOrder);
	}

	private static int validateApplyOrder(int applyOrder) {
		if (applyOrder < 1) {
			throw new IllegalArgumentException("applyOrder must be 1 or greater");
		}
		return applyOrder;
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
