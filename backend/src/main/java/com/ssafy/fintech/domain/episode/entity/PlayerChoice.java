package com.ssafy.fintech.domain.episode.entity;

import com.ssafy.fintech.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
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
    name = "player_choices",
    indexes = {
        @Index(name = "idx_player_choices_session", columnList = "session_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_player_choices_session_episode",
            columnNames = {"session_id", "episode_id"}
        )
    }
)
public class PlayerChoice extends BaseEntity {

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
        name = "episode_id",
        nullable = false,
        columnDefinition = "BINARY(16) REFERENCES episodes(id) ON DELETE CASCADE"
    )
    @JdbcTypeCode(SqlTypes.BINARY)
    private UUID episodeId;

    @Column(
        name = "choice_id",
        nullable = false,
        columnDefinition = "BINARY(16) REFERENCES episode_choices(id) ON DELETE CASCADE"
    )
    @JdbcTypeCode(SqlTypes.BINARY)
    private UUID episodeChoiceId;

    @Column(name = "balance_before", nullable = false)
    private int balanceBefore;

    @Column(name = "balance_after", nullable = false)
    private int balanceAfter;

    @Builder
    private PlayerChoice(
        UUID gameSessionId,
        UUID episodeId,
        UUID episodeChoiceId,
        int balanceBefore,
        int balanceAfter
    ) {
        this.gameSessionId = Objects.requireNonNull(gameSessionId, "gameSessionId must not be null");
        this.episodeId = Objects.requireNonNull(episodeId, "episodeId must not be null");
        this.episodeChoiceId =
            Objects.requireNonNull(episodeChoiceId, "episodeChoiceId must not be null");
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceAfter;
    }
}
