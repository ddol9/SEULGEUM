package com.ssafy.fintech.domain.game.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.game.entity.SessionStoryAnswer;
import com.ssafy.fintech.domain.game.entity.SessionStoryAnswerId;

interface SessionStoryAnswerJpaRepository extends JpaRepository<SessionStoryAnswer, SessionStoryAnswerId> {

	List<SessionStoryAnswer> findBySessionId(UUID sessionId);
}
