package com.ssafy.fintech.domain.quiz.entity;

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
@Table(name = "quiz_questions", indexes = {
	@Index(name = "idx_quiz_questions_episode", columnList = "episode_id")
}, uniqueConstraints = {
	@UniqueConstraint(name = "uq_quiz_questions_episode_number", columnNames = {"episode_id", "question_number"})
})
public class QuizQuestion extends BaseEntity {

	@Id
	@GeneratedValue
	@UuidGenerator
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
	private UUID id;

	@Column(name = "episode_id", nullable = false, columnDefinition = "BINARY(16) REFERENCES episodes(id)")
	@JdbcTypeCode(SqlTypes.BINARY)
	private UUID episodeId;

	@Column(name = "question_number", nullable = false, columnDefinition = "TINYINT")
	private int questionNumber;

	@Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
	private String questionText;

	@Column(name = "explanation", nullable = false, columnDefinition = "TEXT")
	private String explanation;

	@Builder
	private QuizQuestion(UUID episodeId, int questionNumber, String questionText, String explanation) {
		this.episodeId = Objects.requireNonNull(episodeId, "episodeId must not be null");
		this.questionNumber = validateQuestionNumber(questionNumber);
		this.questionText = requireText(questionText, "questionText");
		this.explanation = requireText(explanation, "explanation");
	}

	public void changeExplanation(String explanation) {
		this.explanation = requireText(explanation, "explanation");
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

	private static int validateQuestionNumber(int questionNumber) {
		if (questionNumber < 1 || questionNumber > 5) {
			throw new IllegalArgumentException("questionNumber must be between 1 and 5");
		}
		return questionNumber;
	}
}
