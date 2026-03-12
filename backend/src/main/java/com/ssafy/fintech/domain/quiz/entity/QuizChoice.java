package com.ssafy.fintech.domain.quiz.entity;

import com.ssafy.fintech.domain.quiz.entity.enums.ChoiceLabel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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
@Table(
    name = "quiz_choices",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_quiz_choices_question_label",
            columnNames = {"question_id", "choice_label"}
        )
    }
)
public class QuizChoice {

    @Id
    @GeneratedValue
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(
        name = "question_id",
        nullable = false,
        columnDefinition = "BINARY(16) REFERENCES quiz_questions(id) ON DELETE CASCADE"
    )
    @JdbcTypeCode(SqlTypes.BINARY)
    private UUID quizQuestionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "choice_label", nullable = false, length = 5)
    private ChoiceLabel choiceLabel;

    @Column(name = "choice_text", nullable = false, length = 300)
    private String choiceText;

    @Column(name = "is_correct", nullable = false)
    private boolean isCorrect;

    @Builder
    private QuizChoice(
        UUID quizQuestionId,
        ChoiceLabel choiceLabel,
        String choiceText,
        boolean isCorrect
    ) {
        this.quizQuestionId = Objects.requireNonNull(
            quizQuestionId,
            "quizQuestionId must not be null"
        );
        this.choiceLabel = Objects.requireNonNull(choiceLabel, "choiceLabel must not be null");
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
