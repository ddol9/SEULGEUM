package com.ssafy.fintech.domain.episode.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;

import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.episode.dto.request.StoryChoiceRequest;
import com.ssafy.fintech.domain.episode.dto.response.ChoiceResultResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "에피소드 API", description = "에피소드 진행 관련 기능입니다.")
public interface EpisodeControllerDocs {

	@Operation(summary = "스토리 선택지 선택", description = "스토리 에피소드의 선택지를 선택합니다. "
		+ "선택 결과는 Redis에만 저장(Write-Behind)되며, "
		+ "실제 DB 반영은 세이브 포인트 호출 시 일괄 처리됩니다.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "선택지 처리 성공", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 200,
			  "message": "선택지 처리 성공",
			  "data": {
			    "balanceDelta": -300000,
			    "balanceAfter": 200000,
			    "resultDialogues": [
			      {
			        "dialogueOrder": 1,
			        "speaker": "ME",
			        "talk": "결국 스마트워치를 샀다. 30만원이 사라졌어.",
			        "characterKey": "me_default",
			        "emotion": "sad",
			        "sfxKey": "sfx_money_out"
			      }
			    ]
			  }
			}
			"""))),
		@ApiResponse(responseCode = "400", description = "[INVALID_CHOICE_FOR_EPISODE] 스토리 에피소드가 아니거나 해당 에피소드의 선택지가 아님", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 400,
			  "code": "INVALID_CHOICE_FOR_EPISODE",
			  "message": "해당 에피소드의 선택지가 아닙니다.",
			  "errors": []
			}
			"""))),
		@ApiResponse(responseCode = "403", description = "[SESSION_ACCESS_DENIED] 본인 세션이 아님", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 403,
			  "code": "SESSION_ACCESS_DENIED",
			  "message": "본인의 세션이 아닙니다.",
			  "errors": []
			}
			"""))),
		@ApiResponse(responseCode = "404", description = "[SESSION_NOT_FOUND] 세션 없음", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 404,
			  "code": "SESSION_NOT_FOUND",
			  "message": "게임 세션을 찾을 수 없습니다.",
			  "errors": []
			}
			"""))),
		@ApiResponse(responseCode = "404", description = "[EPISODE_NOT_FOUND] 에피소드 없음", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 404,
			  "code": "EPISODE_NOT_FOUND",
			  "message": "에피소드를 찾을 수 없습니다.",
			  "errors": []
			}
			"""))),
		@ApiResponse(responseCode = "404", description = "[CHOICE_NOT_FOUND] 선택지 없음", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 404,
			  "code": "CHOICE_NOT_FOUND",
			  "message": "선택지를 찾을 수 없습니다.",
			  "errors": []
			}
			"""))),
		@ApiResponse(responseCode = "409", description = "[ALREADY_ANSWERED] 이미 선택한 에피소드", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 409,
			  "code": "ALREADY_ANSWERED",
			  "message": "이미 선택한 에피소드입니다.",
			  "errors": []
			}
			"""))),
		@ApiResponse(responseCode = "409", description = "[SESSION_NOT_ACTIVE] 종료되었거나 포기한 세션", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 409,
			  "code": "SESSION_NOT_ACTIVE",
			  "message": "종료되었거나 포기한 세션입니다.",
			  "errors": []
			}
			""")))
	})
	ResponseEntity<Response<ChoiceResultResponse>> chooseStory(
		@Parameter(hidden = true)
		UUID memberId,
		UUID sessionId,
		UUID episodeId,
		StoryChoiceRequest request);
}
