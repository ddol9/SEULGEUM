package com.ssafy.fintech.domain.game.repository;

import java.util.List;
import java.util.UUID;

import com.ssafy.fintech.domain.game.entity.SessionQuizAnswer;

public interface SessionQuizAnswerRepository {

	List<SessionQuizAnswer> saveAll(List<SessionQuizAnswer> answers);

	List<SessionQuizAnswer> findAllBySessionId(UUID sessionId);
}
