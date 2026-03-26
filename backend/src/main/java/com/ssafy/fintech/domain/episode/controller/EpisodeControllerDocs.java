package com.ssafy.fintech.domain.episode.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;

import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.episode.dto.request.StoryChoiceRequest;
import com.ssafy.fintech.domain.episode.dto.response.ChoiceResultResponse;
import com.ssafy.fintech.domain.episode.dto.response.EpisodeResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Episode", description = "에피소드 API")
public interface EpisodeControllerDocs {

	@Operation(summary = "에피소드 조회", description = "month/week에 해당하는 에피소드를 조회합니다. month=1, week=0이면 PROLOGUE, 그 외 week=0이면 QUIZ, week=1~3이면 STORY, week=4이면 SEMINAR를 반환합니다.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "에피소드 조회 성공 (타입별 예시 선택 가능)", content = @Content(mediaType = "application/json", examples = {
			@ExampleObject(name = "PROLOGUE", value = """
				{
				  "status": 200,
				  "message": "에피소드 조회 성공",
				  "data": {
				    "type": "PROLOGUE",
				    "result": {
				      "episodeId": "ep-uuid",
				      "title": "금융 생활을 시작하는 나",
				      "scenes": [
				        {
				          "sceneOrder": 1,
				          "backgroundKey": "office_day",
				          "backgroundSubKey": null,
				          "dialogues": [
				            {
				              "dialogueOrder": 1,
				              "speaker": "ME",
				              "talk": "안녕하세요, 저는 김싸피예요.",
				              "characterKey": "me_default",
				              "emotion": "neutral",
				              "sfxKey": null
				            }
				          ]
				        }
				      ]
				    }
				  }
				}
				"""),
			@ExampleObject(name = "STORY", value = """
				{
				  "status": 200,
				  "message": "에피소드 조회 성공",
				  "data": {
				    "type": "STORY",
				    "result": {
				      "episodeId": "ep-uuid",
				      "title": "스마트워치가 갖고 싶어",
				      "scenes": [
				        {
				          "sceneOrder": 1,
				          "backgroundKey": "home_morning",
				          "backgroundSubKey": null,
				          "dialogues": [
				            {
				              "dialogueOrder": 1,
				              "speaker": "ME",
				              "talk": "출근하다가 스마트워치 광고를 봤어.",
				              "characterKey": "me_default",
				              "emotion": "neutral",
				              "sfxKey": null
				            }
				          ]
				        }
				      ],
				      "choices": [
				        {
				          "choiceId": "choice-uuid-a",
				          "displayCost": "30만원 소비",
				          "description": "지금 바로 구매한다."
				        },
				        {
				          "choiceId": "choice-uuid-b",
				          "displayCost": "0원",
				          "description": "다음에 사기로 한다."
				        }
				      ]
				    }
				  }
				}
				"""),
			@ExampleObject(name = "QUIZ", value = """
				{
				  "status": 200,
				  "message": "에피소드 조회 성공",
				  "data": {
				    "type": "QUIZ",
				    "result": {
				      "episodeId": "ep-uuid",
				      "title": "2월 복습 퀴즈",
				      "questions": [
				        {
				          "questionId": "q-uuid",
				          "questionOrder": 1,
				          "questionText": "스미싱 문자를 받았을 때 올바른 행동은?",
				          "choices": [
				            { "choiceId": "c-uuid-a", "choiceText": "링크를 클릭한다." },
				            { "choiceId": "c-uuid-b", "choiceText": "문자를 삭제한다." }
				          ]
				        }
				      ]
				    }
				  }
				}
				"""),
			@ExampleObject(name = "SEMINAR", value = """
				{
				  "status": 200,
				  "message": "에피소드 조회 성공",
				  "data": {
				    "type": "SEMINAR",
				    "result": {
				      "episodeId": "ep-uuid",
				      "seminarTitle": "1월 학습 (돈이 무엇인지 알아보기)",
				      "summary": "돈의 기본 개념과 필요성 알아보기",
				      "sections": [
				        {
				          "id": "section-uuid",
				          "displayOrder": 1,
				          "title": "돈은 무엇일까?",
				          "summary": null,
				          "slidePoints": [
				            {
				              "id": "point-uuid",
				              "displayOrder": 1,
				              "header": "돈은 물건을 살 때 쓰는 것",
				              "description": null,
				              "slideItems": [
				                { "id": "item-uuid-1", "displayOrder": 1, "content": "돈으로 물건을 살 수 있어요" },
				                { "id": "item-uuid-2", "displayOrder": 2, "content": "돈이 없으면 물건을 사기 어려워요" },
				                { "id": "item-uuid-3", "displayOrder": 3, "content": "우리는 매일 돈을 사용해요" }
				              ]
				            }
				          ]
				        }
				      ]
				    }
				  }
				}
				""")
		})),
		@ApiResponse(responseCode = "400", description = "[INVALID_EPISODE_PROGRESS] 현재 진행 위치와 요청 month/week 불일치", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 400,
			  "code": "INVALID_EPISODE_PROGRESS",
			  "message": "현재 진행 위치와 요청 month/week가 일치하지 않습니다.",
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
		@ApiResponse(responseCode = "404", description = "[SESSION_NOT_FOUND / EPISODE_NOT_FOUND]", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 404,
			  "code": "EPISODE_NOT_FOUND",
			  "message": "에피소드를 찾을 수 없습니다.",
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
	ResponseEntity<Response<EpisodeResponse>> getEpisode(
		@Parameter(hidden = true)
		UUID memberId,
		UUID sessionId,
		int month,
		int week);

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
			        "sfxKey": "sfx_money_out",
			        "backgroundKey": "room",
			        "backgroundSubKey": "after_buy"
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
