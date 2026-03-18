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
import jakarta.persistence.UniqueConstraint;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import com.ssafy.fintech.common.entity.BaseEntity;
import com.ssafy.fintech.domain.episode.entity.enums.ChoiceLabel;
import com.ssafy.fintech.domain.episode.entity.enums.ReportCategory;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "story_choice_options", indexes = {
	@Index(name = "idx_story_choice_options_episode", columnList = "episode_id")
}, uniqueConstraints = {
	@UniqueConstraint(name = "uq_story_choice_options_episode_label", columnNames = {"episode_id", "option_label"})
})
public class StoryChoiceOption extends BaseEntity {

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
	@Column(name = "option_label", nullable = false, length = 5)
	private ChoiceLabel optionLabel;

	@Column(name = "display_cost", nullable = false, length = 50)
	private String displayCost;

	@Column(name = "description", nullable = false, length = 300)
	private String description;

	@Column(name = "balance_delta", nullable = false)
	private int balanceDelta;

	@Enumerated(EnumType.STRING)
	@Column(name = "report_category", nullable = false, length = 20)
	private ReportCategory reportCategory;

	@Builder
	private StoryChoiceOption(
		UUID episodeId,
		ChoiceLabel optionLabel,
		String displayCost,
		String description,
		int balanceDelta,
		ReportCategory reportCategory) {
		this.episodeId = Objects.requireNonNull(episodeId, "episodeId must not be null");
		this.optionLabel = Objects.requireNonNull(optionLabel, "optionLabel must not be null");
		this.displayCost = requireText(displayCost, "displayCost");
		this.description = requireText(description, "description");
		this.balanceDelta = balanceDelta;
		this.reportCategory = reportCategory == null ? ReportCategory.NONE : reportCategory;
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
