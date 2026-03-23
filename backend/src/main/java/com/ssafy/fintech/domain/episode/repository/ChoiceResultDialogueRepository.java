package com.ssafy.fintech.domain.episode.repository;

import java.util.List;
import java.util.UUID;

import com.ssafy.fintech.domain.episode.entity.ChoiceResultDialogue;

public interface ChoiceResultDialogueRepository {

	List<ChoiceResultDialogue> findByStoryChoiceOptionIdOrderByOrderIndex(UUID storyChoiceOptionId);
}
