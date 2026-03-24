package com.ssafy.fintech.domain.quiz.controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.quiz.dto.request.QuizAnswerRequest;
import com.ssafy.fintech.domain.quiz.dto.response.QuizAnswerResponse;
import com.ssafy.fintech.domain.quiz.service.QuizService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
public class QuizController implements QuizControllerDocs {

	private final QuizService quizService;

	@PostMapping("/{sessionId}/episodes/{episodeId}/quiz-answers")
	@Override
	public ResponseEntity<Response<QuizAnswerResponse>> submitQuizAnswer(
		@Login
		UUID memberId,
		@PathVariable
		UUID sessionId,
		@PathVariable
		UUID episodeId,
		@RequestBody @Valid
		QuizAnswerRequest request) {
		QuizAnswerResponse response = quizService.submitQuizAnswer(memberId, sessionId, episodeId, request);
		return Response.ok("퀴즈 답안 여부 채점 성공", response);
	}
}
