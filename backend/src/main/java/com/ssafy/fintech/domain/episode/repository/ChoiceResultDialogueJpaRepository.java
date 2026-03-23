package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.episode.entity.ChoiceResultDialogue;

interface ChoiceResultDialogueJpaRepository extends JpaRepository<ChoiceResultDialogue, UUID> {

	List<ChoiceResultDialogue> findByStoryChoiceOptionIdOrderByOrderIndex(UUID storyChoiceOptionId);
}
