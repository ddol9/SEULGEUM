package com.ssafy.fintech.domain.episode.entity;

import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import com.ssafy.fintech.common.entity.BaseEntity;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "episode_assets", indexes = {
	@Index(name = "idx_episode_assets_episode", columnList = "episode_id")
}, uniqueConstraints = {
	@UniqueConstraint(name = "uq_episode_assets_episode_scene", columnNames = {"episode_id", "scene_key", "gender"})
})
public class EpisodeAsset extends BaseEntity {

	@Id
	@GeneratedValue
	@UuidGenerator
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
	private UUID id;

	@Column(name = "episode_id", nullable = false, columnDefinition = "BINARY(16)")
	@JdbcTypeCode(SqlTypes.BINARY)
	private UUID episodeId;

	@Column(name = "scene_key", nullable = false, length = 100)
	private String sceneKey;

	@Column(name = "scene_order", nullable = false, columnDefinition = "TINYINT")
	private int sceneOrder;

	@Column(name = "background_key", nullable = false, length = 100)
	private String backgroundKey;

	@Column(name = "background_sub_key", length = 100)
	private String backgroundSubKey;

	@Column(name = "gender", length = 10)
	private String gender;

	@Builder
	private EpisodeAsset(
		UUID episodeId,
		String sceneKey,
		int sceneOrder,
		String backgroundKey,
		String backgroundSubKey,
		String gender) {
		this.episodeId = Objects.requireNonNull(episodeId, "episodeId must not be null");
		this.sceneKey = requireText(sceneKey, "sceneKey");
		this.sceneOrder = validateSceneOrder(sceneOrder);
		this.backgroundKey = requireText(backgroundKey, "backgroundKey");
		this.backgroundSubKey = normalizeOptionalText(backgroundSubKey);
		this.gender = normalizeOptionalText(gender);
	}

	private static int validateSceneOrder(int sceneOrder) {
		if (sceneOrder < 1) {
			throw new IllegalArgumentException("sceneOrder must be 1 or greater");
		}
		return sceneOrder;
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
