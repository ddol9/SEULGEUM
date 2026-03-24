package com.ssafy.fintech.domain.quiz.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.ssafy.fintech.domain.quiz.dto.response.CachedQuizAnswerDto;
import com.ssafy.fintech.domain.quiz.repository.QuizAnswerRedisRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class QuizCacheServiceImpl implements QuizCacheService {

	private final QuizAnswerRedisRepository quizAnswerRedisRepository;

	@Override
	public void cacheQuizAnswer(UUID sessionId, UUID questionId, UUID choiceId, boolean isCorrect) {
		quizAnswerRedisRepository.saveQuizAnswer(sessionId, questionId, choiceId, isCorrect);
	}

	@Override
	public List<CachedQuizAnswerDto> getQuizAnswers(UUID sessionId) {
		return quizAnswerRedisRepository.findAllAnswers(sessionId);
	}

	@Override
	public void clearSession(UUID sessionId) {
		quizAnswerRedisRepository.deleteAnswers(sessionId);
	}
}
