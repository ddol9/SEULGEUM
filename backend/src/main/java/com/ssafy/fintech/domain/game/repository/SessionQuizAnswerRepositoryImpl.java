package com.ssafy.fintech.domain.game.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.game.entity.SessionQuizAnswer;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class SessionQuizAnswerRepositoryImpl implements SessionQuizAnswerRepository {

	private final SessionQuizAnswerJpaRepository sessionQuizAnswerJpaRepository;

	@Override
	public List<SessionQuizAnswer> findAllBySessionId(UUID sessionId) {
		return sessionQuizAnswerJpaRepository.findBySessionId(sessionId);
	}

	@Override
	public List<SessionQuizAnswer> saveAll(List<SessionQuizAnswer> answers) {
		return sessionQuizAnswerJpaRepository.saveAll(answers);
	}
}
