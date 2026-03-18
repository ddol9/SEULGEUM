package com.ssafy.fintech.domain.game.entity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@IdClass(SessionStoryAnswerId.class)
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "session_story_answers", indexes = {
	@Index(name = "idx_story_answers_session", columnList = "session_id")
})
public class SessionStoryAnswer {

	@Id
	@Column(name = "session_id", nullable = false, columnDefinition = "BINARY(16) REFERENCES game_sessions(id)")
	@JdbcTypeCode(SqlTypes.BINARY)
	private UUID sessionId;

	@Id
	@Column(name = "episode_id", nullable = false, columnDefinition = "BINARY(16) REFERENCES episodes(id)")
	@JdbcTypeCode(SqlTypes.BINARY)
	private UUID episodeId;

	@Column(name = "choice_id", nullable = false, columnDefinition = "BINARY(16) REFERENCES story_choice_options(id)")
	@JdbcTypeCode(SqlTypes.BINARY)
	private UUID choiceId;

	@CreatedDate
	@Column(name = "answered_at", nullable = false, updatable = false)
	private LocalDateTime answeredAt;

	@Builder
	private SessionStoryAnswer(UUID sessionId, UUID episodeId, UUID choiceId) {
		this.sessionId = Objects.requireNonNull(sessionId, "sessionId must not be null");
		this.episodeId = Objects.requireNonNull(episodeId, "episodeId must not be null");
		this.choiceId = Objects.requireNonNull(choiceId, "choiceId must not be null");
	}
}
