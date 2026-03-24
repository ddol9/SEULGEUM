package com.ssafy.fintech.domain.game.repository;

import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.game.entity.GameSession;

public interface GameSessionRepository {

	GameSession save(GameSession gameSession);

	Optional<GameSession> findById(UUID sessionId);

	Optional<GameSession> findInProgressByMemberId(UUID memberId);
}
