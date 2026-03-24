package com.ssafy.fintech.domain.quiz.service;

import java.util.List;
import java.util.UUID;

import com.ssafy.fintech.domain.quiz.dto.response.CachedQuizAnswerDto;

public interface QuizCacheService {

	void cacheQuizAnswer(UUID sessionId, UUID questionId, UUID choiceId, boolean isCorrect);

	List<CachedQuizAnswerDto> getQuizAnswers(UUID sessionId);

	void clearSession(UUID sessionId);
}
