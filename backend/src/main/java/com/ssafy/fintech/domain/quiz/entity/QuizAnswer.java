package com.ssafy.fintech.domain.quiz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Getter
@Entity
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
    name = "quiz_answers",
    indexes = {
        @Index(name = "idx_quiz_answers_session", columnList = "session_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_quiz_answers_session_question",
            columnNames = {"session_id", "question_id"}
        )
    }
)
public class QuizAnswer {

    @Id
    @GeneratedValue
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(
        name = "session_id",
        nullable = false,
        columnDefinition = "BINARY(16) REFERENCES game_sessions(id) ON DELETE CASCADE"
    )
    @JdbcTypeCode(SqlTypes.BINARY)
    private UUID gameSessionId;

    @Column(
        name = "question_id",
        nullable = false,
        columnDefinition = "BINARY(16) REFERENCES quiz_questions(id) ON DELETE CASCADE"
    )
    @JdbcTypeCode(SqlTypes.BINARY)
    private UUID quizQuestionId;

    @Column(
        name = "choice_id",
        nullable = false,
        columnDefinition = "BINARY(16) REFERENCES quiz_choices(id) ON DELETE CASCADE"
    )
    @JdbcTypeCode(SqlTypes.BINARY)
    private UUID quizChoiceId;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    private QuizAnswer(UUID gameSessionId, UUID quizQuestionId, UUID quizChoiceId) {
        this.gameSessionId = Objects.requireNonNull(
            gameSessionId,
            "gameSessionId must not be null"
        );
        this.quizQuestionId = Objects.requireNonNull(
            quizQuestionId,
            "quizQuestionId must not be null"
        );
        this.quizChoiceId = Objects.requireNonNull(quizChoiceId, "quizChoiceId must not be null");
    }
}
