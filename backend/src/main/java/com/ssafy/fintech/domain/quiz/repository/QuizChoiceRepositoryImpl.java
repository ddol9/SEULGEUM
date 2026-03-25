package com.ssafy.fintech.domain.quiz.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.quiz.entity.QuizChoice;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class QuizChoiceRepositoryImpl implements QuizChoiceRepository {

	private final QuizChoiceJpaRepository quizChoiceJpaRepository;

	@Override
	public Optional<QuizChoice> findById(UUID id) {
		return quizChoiceJpaRepository.findById(id);
	}

	@Override
	public List<QuizChoice> findAllById(List<UUID> ids) {
		return quizChoiceJpaRepository.findAllById(ids);
	}

	@Override
	public Optional<QuizChoice> findByIdAndQuestionId(UUID id, UUID questionId) {
		return quizChoiceJpaRepository.findByIdAndQuestionId(id, questionId);
	}

	@Override
	public List<QuizChoice> findByQuestionIdIn(List<UUID> questionIds) {
		return quizChoiceJpaRepository.findByQuestionIdIn(questionIds);
	}
}
