package com.ssafy.fintech.domain.episode.dto.response;

import java.util.List;

import com.ssafy.fintech.domain.episode.entity.Dialogue;
import com.ssafy.fintech.domain.episode.entity.EpisodeAsset;

public record SceneDto(int sceneOrder, String backgroundKey, String backgroundSubKey, List<DialogueDto> dialogues) {

	public static SceneDto of(EpisodeAsset asset, List<Dialogue> dialogues, String nickname) {
		return new SceneDto(
			asset.getSceneOrder(),
			asset.getBackgroundKey(),
			asset.getBackgroundSubKey(),
			dialogues.stream().map(d -> DialogueDto.from(d, nickname)).toList());
	}

	public static SceneDto ofPrologue(EpisodeAsset asset, List<Dialogue> dialogues, String nickname) {
		return new SceneDto(
			asset.getSceneOrder(),
			asset.getBackgroundKey(),
			asset.getBackgroundSubKey(),
			dialogues.stream().map(d -> DialogueDto.from(d, nickname)).toList());
	}
}
