package com.ssafy.fintech.domain.episode.entity;

import com.ssafy.fintech.domain.episode.entity.enums.ChoiceLabel;
import com.ssafy.fintech.domain.episode.entity.enums.ReportCategory;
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
    name = "episode_choices",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_episode_choices_episode_label",
            columnNames = {"episode_id", "choice_label"}
        )
    }
)
public class EpisodeChoice {

    @Id
    @GeneratedValue
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(
        name = "episode_id",
        nullable = false,
        columnDefinition = "BINARY(16) REFERENCES episodes(id) ON DELETE CASCADE"
    )
    @JdbcTypeCode(SqlTypes.BINARY)
    private UUID episodeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "choice_label", nullable = false, length = 5)
    private ChoiceLabel choiceLabel;

    @Column(name = "description", nullable = false, length = 300)
    private String description;

    @Column(name = "result_dialogue", length = 300)
    private String resultDialogue;

    @Column(name = "balance_delta", nullable = false)
    private int balanceDelta;

    @Enumerated(EnumType.STRING)
    @Column(name = "report_category", nullable = false, length = 20)
    private ReportCategory reportCategory;

    @Column(name = "is_counted", nullable = false)
    private boolean counted;

    @Builder
    private EpisodeChoice(
        UUID episodeId,
        ChoiceLabel choiceLabel,
        String description,
        String resultDialogue,
        int balanceDelta,
        ReportCategory reportCategory,
        boolean counted
    ) {
        this.episodeId = Objects.requireNonNull(episodeId, "episodeId must not be null");
        this.choiceLabel = Objects.requireNonNull(choiceLabel, "choiceLabel must not be null");
        this.description = requireText(description, "description");
        this.resultDialogue = normalizeOptionalText(resultDialogue);
        this.balanceDelta = balanceDelta;
        this.reportCategory = reportCategory == null ? ReportCategory.NONE : reportCategory;
        this.counted = counted;
    }

    public void changeDescription(String description) {
        this.description = requireText(description, "description");
    }

    public void changeResultDialogue(String resultDialogue) {
        this.resultDialogue = normalizeOptionalText(resultDialogue);
    }

    public void changeReportCategory(ReportCategory reportCategory) {
        this.reportCategory = reportCategory == null ? ReportCategory.NONE : reportCategory;
    }

    public void markCounted(boolean counted) {
        this.counted = counted;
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
