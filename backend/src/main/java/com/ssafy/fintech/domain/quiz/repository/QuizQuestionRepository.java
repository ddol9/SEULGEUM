package com.ssafy.fintech.domain.quiz.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.quiz.entity.QuizQuestion;

public interface QuizQuestionRepository {

	List<QuizQuestion> findAllById(List<UUID> ids);

	Optional<QuizQuestion> findById(UUID id);

	Optional<QuizQuestion> findByIdAndEpisodeId(UUID id, UUID episodeId);

	List<QuizQuestion> findByEpisodeId(UUID episodeId);
}
