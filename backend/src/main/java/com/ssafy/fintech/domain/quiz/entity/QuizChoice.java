package com.ssafy.fintech.domain.quiz.entity;

import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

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
@Table(name = "quiz_choices", indexes = {
	@Index(name = "idx_quiz_choices_question", columnList = "question_id")
})
public class QuizChoice extends BaseEntity {

	@Id
	@GeneratedValue
	@UuidGenerator
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
	private UUID id;

	@Column(name = "question_id", nullable = false, columnDefinition = "BINARY(16) REFERENCES quiz_questions(id)")
	@JdbcTypeCode(SqlTypes.BINARY)
	private UUID questionId;

	@Column(name = "choice_text", nullable = false, length = 300)
	private String choiceText;

	@Column(name = "is_correct", nullable = false)
	private boolean isCorrect;

	@Builder
	private QuizChoice(UUID questionId, String choiceText, boolean isCorrect) {
		this.questionId = Objects.requireNonNull(questionId, "questionId must not be null");
		this.choiceText = requireText(choiceText, "choiceText");
		this.isCorrect = isCorrect;
	}

	public void markCorrect(boolean isCorrect) {
		this.isCorrect = isCorrect;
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
