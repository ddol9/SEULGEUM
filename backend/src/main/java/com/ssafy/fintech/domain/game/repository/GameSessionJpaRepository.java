package com.ssafy.fintech.domain.game.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;

public interface GameSessionJpaRepository extends JpaRepository<GameSession, UUID> {
	Optional<GameSession> findFirstByMemberIdAndStatus(UUID memberId, GameSessionStatus status);
}
