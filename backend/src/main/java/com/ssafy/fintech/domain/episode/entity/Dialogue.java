package com.ssafy.fintech.domain.episode.entity;

import com.ssafy.fintech.domain.episode.entity.enums.SpeakerType;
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
    name = "dialogues",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_dialogues_episode_order",
            columnNames = {"episode_id", "order_index"}
        )
    }
)
public class Dialogue {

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
    @Column(name = "speaker", nullable = false, length = 20)
    private SpeakerType speaker;

    @Column(name = "talk", nullable = false, columnDefinition = "TEXT")
    private String talk;

    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    @Builder
    private Dialogue(UUID episodeId, SpeakerType speaker, String talk, int orderIndex) {
        this.episodeId = Objects.requireNonNull(episodeId, "episodeId must not be null");
        this.speaker = Objects.requireNonNull(speaker, "speaker must not be null");
        this.talk = requireText(talk, "talk");
        this.orderIndex = validateOrder(orderIndex);
    }

    public void changeTalk(String talk) {
        this.talk = requireText(talk, "talk");
    }

    private static int validateOrder(int orderIndex) {
        if (orderIndex < 1) {
            throw new IllegalArgumentException("orderIndex must be 1 or greater");
        }
        return orderIndex;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return trimmed;
    }
}
