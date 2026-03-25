package com.ssafy.fintech.domain.game.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.game.entity.SessionStoryAnswer;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class SessionStoryAnswerRepositoryImpl implements SessionStoryAnswerRepository {

	private final SessionStoryAnswerJpaRepository sessionStoryAnswerJpaRepository;

	@Override
	public List<SessionStoryAnswer> saveAll(List<SessionStoryAnswer> answers) {
		return sessionStoryAnswerJpaRepository.saveAll(answers);
	}

	@Override
	public List<SessionStoryAnswer> findAllBySessionId(UUID sessionId) {
		return sessionStoryAnswerJpaRepository.findBySessionId(sessionId);
	}
}
