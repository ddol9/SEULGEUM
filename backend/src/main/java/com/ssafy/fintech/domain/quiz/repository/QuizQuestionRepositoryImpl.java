package com.ssafy.fintech.domain.quiz.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.quiz.entity.QuizQuestion;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class QuizQuestionRepositoryImpl implements QuizQuestionRepository {

	private final QuizQuestionJpaRepository quizQuestionJpaRepository;

	@Override
	public Optional<QuizQuestion> findById(UUID id) {
		return quizQuestionJpaRepository.findById(id);
	}

	@Override
	public List<QuizQuestion> findAllById(List<UUID> ids) {
		return quizQuestionJpaRepository.findAllById(ids);
	}

	@Override
	public Optional<QuizQuestion> findByIdAndEpisodeId(UUID id, UUID episodeId) {
		return quizQuestionJpaRepository.findByIdAndEpisodeId(id, episodeId);
	}

	@Override
	public List<QuizQuestion> findByEpisodeId(UUID episodeId) {
		return quizQuestionJpaRepository.findByEpisodeIdOrderByQuestionNumber(episodeId);
	}
}
