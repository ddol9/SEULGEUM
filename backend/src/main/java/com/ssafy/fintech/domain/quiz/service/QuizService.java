package com.ssafy.fintech.domain.quiz.service;

import java.util.UUID;

import com.ssafy.fintech.domain.quiz.dto.request.QuizAnswerRequest;
import com.ssafy.fintech.domain.quiz.dto.response.QuizAnswerResponse;

public interface QuizService {

	QuizAnswerResponse submitQuizAnswer(UUID memberId, UUID sessionId, UUID episodeId, QuizAnswerRequest request);
}
