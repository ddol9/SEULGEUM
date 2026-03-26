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
import com.ssafy.fintech.domain.episode.entity.enums.SpeakerType;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "choice_result_dialogues", indexes = {
	@Index(name = "idx_result_dialogues_option", columnList = "story_choice_option_id")
})
public class ChoiceResultDialogue extends BaseEntity {

	@Id
	@GeneratedValue
	@UuidGenerator
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
	private UUID id;

	@Column(name = "story_choice_option_id", nullable = false, columnDefinition = "BINARY(16)")
	@JdbcTypeCode(SqlTypes.BINARY)
	private UUID storyChoiceOptionId;

	@Column(name = "order_index", nullable = false, columnDefinition = "TINYINT")
	private int orderIndex;

	@Enumerated(EnumType.STRING)
	@Column(name = "speaker", nullable = false, length = 20)
	private SpeakerType speaker;

	@Column(name = "talk", nullable = false, columnDefinition = "TEXT")
	private String talk;

	@Column(name = "character_key", length = 100)
	private String characterKey;

	@Column(name = "emotion", length = 50)
	private String emotion;

	@Column(name = "sfx_key", length = 100)
	private String sfxKey;

	@Column(name = "background_key", length = 100)
	private String backgroundKey;

	@Column(name = "background_sub_key", length = 100)
	private String backgroundSubKey;

	@Builder
	private ChoiceResultDialogue(
		UUID storyChoiceOptionId,
		int orderIndex,
		SpeakerType speaker,
		String talk,
		String characterKey,
		String emotion,
		String sfxKey,
		String backgroundKey,
		String backgroundSubKey) {
		this.storyChoiceOptionId = Objects.requireNonNull(
			storyChoiceOptionId,
			"storyChoiceOptionId must not be null");
		this.orderIndex = validateOrderIndex(orderIndex);
		this.speaker = Objects.requireNonNull(speaker, "speaker must not be null");
		this.talk = requireText(talk, "talk");
		this.characterKey = normalizeOptionalText(characterKey);
		this.emotion = normalizeOptionalText(emotion);
		this.sfxKey = normalizeOptionalText(sfxKey);
		this.backgroundKey = normalizeOptionalText(backgroundKey);
		this.backgroundSubKey = normalizeOptionalText(backgroundSubKey);
	}

	private static int validateOrderIndex(int orderIndex) {
		if (orderIndex < 1) {
			throw new IllegalArgumentException("orderIndex must be 1 or greater");
		}
		return orderIndex;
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
