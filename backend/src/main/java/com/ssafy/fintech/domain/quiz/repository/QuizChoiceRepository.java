package com.ssafy.fintech.domain.quiz.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.quiz.entity.QuizChoice;

public interface QuizChoiceRepository {

	List<QuizChoice> findAllById(List<UUID> ids);

	Optional<QuizChoice> findById(UUID id);

	Optional<QuizChoice> findByIdAndQuestionId(UUID id, UUID questionId);

	List<QuizChoice> findByQuestionIdIn(List<UUID> questionIds);
}
