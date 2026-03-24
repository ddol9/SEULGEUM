package com.ssafy.fintech.domain.quiz.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.quiz.dto.request.QuizAnswerRequest;
import com.ssafy.fintech.domain.quiz.dto.response.QuizAnswerResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Quiz", description = "퀴즈 API")
public interface QuizControllerDocs {

	@Operation(summary = "퀴즈 정답 제출", description = "퀴즈 문항에 대한 정답을 제출합니다. 첫 제출만 Redis에 기록되며, 재시도 시에는 정답 여부만 반환합니다.")
	@RequestBody(required = true, content = @Content(mediaType = "application/json", schema = @Schema(implementation = QuizAnswerRequest.class), examples = @ExampleObject(name = "퀴즈 정답 제출 요청", value = """
		{
		  "questionId": "550e8400-e29b-41d4-a716-446655440000",
		  "choiceId": "660e8400-e29b-41d4-a716-446655440001"
		}
		""")))
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "퀴즈 정답 제출 성공", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 200,
			  "message": "퀴즈 답안 여부 채점 성공",
			  "data": {
			    "isCorrect": true,
			    "description": "돈은 물건을 사기 위해 사용해요. 음식, 옷, 필요한 물건을 살 수 있어요."
			  }
			}
			"""))),
		@ApiResponse(responseCode = "400", description = "잘못된 요청 (에피소드 타입 불일치, 문항/보기 불일치)", content = @Content(mediaType = "application/json", examples = {
			@ExampleObject(name = "에피소드 타입 불일치", value = """
				{
				  "status": 400,
				  "code": "EPISODE_TYPE_MISMATCH",
				  "message": "퀴즈 에피소드가 아닙니다.",
				  "errors": []
				}
				"""),
			@ExampleObject(name = "문항/보기 불일치", value = """
				{
				  "status": 400,
				  "code": "INVALID_CHOICE_FOR_QUESTION",
				  "message": "해당 문항에 속하지 않는 보기입니다.",
				  "errors": []
				}
				""")
		})),
		@ApiResponse(responseCode = "403", description = "세션 접근 권한 없음", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 403,
			  "code": "SESSION_ACCESS_DENIED",
			  "message": "해당 세션에 접근할 권한이 없습니다.",
			  "errors": []
			}
			"""))),
		@ApiResponse(responseCode = "404", description = "리소스를 찾을 수 없음", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 404,
			  "code": "SESSION_NOT_FOUND",
			  "message": "존재하지 않는 세션입니다.",
			  "errors": []
			}
			"""))),
		@ApiResponse(responseCode = "409", description = "세션이 진행 중이 아님", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
			{
			  "status": 409,
			  "code": "SESSION_NOT_ACTIVE",
			  "message": "진행 중인 세션이 아닙니다.",
			  "errors": []
			}
			""")))
	})
	ResponseEntity<Response<QuizAnswerResponse>> submitQuizAnswer(
		@Parameter(hidden = true) @Login
		UUID memberId,
		@Parameter(description = "세션 ID", required = true)
		UUID sessionId,
		@Parameter(description = "에피소드 ID", required = true)
		UUID episodeId,
		@org.springframework.web.bind.annotation.RequestBody
		QuizAnswerRequest request);
}
