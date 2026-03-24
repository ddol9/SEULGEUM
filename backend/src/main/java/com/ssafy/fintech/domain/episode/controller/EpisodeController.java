package com.ssafy.fintech.domain.episode.controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.episode.dto.request.StoryChoiceRequest;
import com.ssafy.fintech.domain.episode.dto.response.ChoiceResultResponse;
import com.ssafy.fintech.domain.episode.dto.response.EpisodeResponse;
import com.ssafy.fintech.domain.episode.service.EpisodeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/sessions/{sessionId}/episodes")
public class EpisodeController implements EpisodeControllerDocs {

	private final EpisodeService episodeService;

	@GetMapping
	@Override
	public ResponseEntity<Response<EpisodeResponse>> getEpisode(
		@Login
		UUID memberId,
		@PathVariable
		UUID sessionId,
		@RequestParam
		int month,
		@RequestParam
		int week) {

		EpisodeResponse response = episodeService.getEpisode(memberId, sessionId, month, week);
		return Response.ok("에피소드 조회 성공", response);
	}

	@PostMapping("/{episodeId}/choices")
	@Override
	public ResponseEntity<Response<ChoiceResultResponse>> chooseStory(
		@Login
		UUID memberId,
		@PathVariable
		UUID sessionId,
		@PathVariable
		UUID episodeId,
		@RequestBody @Valid
		StoryChoiceRequest request) {

		ChoiceResultResponse response = episodeService.chooseStory(memberId, sessionId, episodeId, request);
		return Response.ok("선택지 처리 성공", response);
	}
}
