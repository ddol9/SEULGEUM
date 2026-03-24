package com.ssafy.fintech.domain.quiz.repository;

import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.quiz.entity.QuizQuestion;

public interface QuizQuestionRepository {

	Optional<QuizQuestion> findById(UUID id);

	Optional<QuizQuestion> findByIdAndEpisodeId(UUID id, UUID episodeId);
}
