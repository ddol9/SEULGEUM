package com.ssafy.fintech.domain.quiz.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.quiz.entity.QuizQuestion;

interface QuizQuestionJpaRepository extends JpaRepository<QuizQuestion, UUID> {

	Optional<QuizQuestion> findByIdAndEpisodeId(UUID id, UUID episodeId);

	List<QuizQuestion> findByEpisodeIdOrderByQuestionNumber(UUID episodeId);
}
