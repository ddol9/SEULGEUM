package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.episode.entity.ChoiceResultDialogue;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ChoiceResultDialogueRepositoryImpl implements ChoiceResultDialogueRepository {

	private final ChoiceResultDialogueJpaRepository jpaRepository;

	@Override
	public List<ChoiceResultDialogue> findByStoryChoiceOptionIdOrderByOrderIndex(UUID storyChoiceOptionId) {
		return jpaRepository.findByStoryChoiceOptionIdOrderByOrderIndex(storyChoiceOptionId);
	}
}
