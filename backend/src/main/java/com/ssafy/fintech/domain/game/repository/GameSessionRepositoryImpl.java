package com.ssafy.fintech.domain.game.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class GameSessionRepositoryImpl implements GameSessionRepository {

	private final GameSessionJpaRepository gameSessionJpaRepository;
	@SuppressWarnings("unused")
	private final GameSessionDslRepository gameSessionDslRepository;

	@Override
	public GameSession save(GameSession gameSession) {
		return gameSessionJpaRepository.save(gameSession);
	}

	@Override
	public Optional<GameSession> findById(UUID sessionId) {
		return gameSessionJpaRepository.findById(sessionId);
	}

	@Override
	public Optional<GameSession> findInProgressByMemberId(UUID memberId) {
		return gameSessionJpaRepository.findFirstByMemberIdAndStatus(memberId, GameSessionStatus.IN_PROGRESS);
	}
}
