package com.ssafy.fintech.domain.quiz.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.quiz.entity.QuizChoice;

interface QuizChoiceJpaRepository extends JpaRepository<QuizChoice, UUID> {

	Optional<QuizChoice> findByIdAndQuestionId(UUID id, UUID questionId);
}
