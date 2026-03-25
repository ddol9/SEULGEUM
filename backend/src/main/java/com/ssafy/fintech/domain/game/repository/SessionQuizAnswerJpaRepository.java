package com.ssafy.fintech.domain.game.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.game.entity.SessionQuizAnswer;
import com.ssafy.fintech.domain.game.entity.SessionQuizAnswerId;

interface SessionQuizAnswerJpaRepository extends JpaRepository<SessionQuizAnswer, SessionQuizAnswerId> {

	List<SessionQuizAnswer> findBySessionId(UUID sessionId);
}
