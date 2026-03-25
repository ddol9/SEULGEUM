package com.ssafy.fintech.domain.game.repository;

import java.util.List;
import java.util.UUID;

import com.ssafy.fintech.domain.game.entity.SessionStoryAnswer;

public interface SessionStoryAnswerRepository {

	List<SessionStoryAnswer> saveAll(List<SessionStoryAnswer> answers);

	List<SessionStoryAnswer> findAllBySessionId(UUID sessionId);
}
