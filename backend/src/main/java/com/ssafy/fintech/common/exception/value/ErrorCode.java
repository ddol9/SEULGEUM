package com.ssafy.fintech.common.exception.value;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
	// auth
	INVALID_AUTH_CODE(HttpStatus.UNAUTHORIZED.value(), "INVALID_AUTH_CODE", "유효하지 않거나 만료된 인증 코드입니다."),
	AUTHENTICATION_REQUIRED(HttpStatus.UNAUTHORIZED.value(), "AUTHENTICATION_REQUIRED", "로그인이 필요한 서비스입니다."),
	AUTHENTICATION_FAILED(HttpStatus.UNAUTHORIZED.value(), "AUTHENTICATION_FAILED", "인증에 실패했습니다."),
	OAUTH2_LOGIN_FAILED(HttpStatus.UNAUTHORIZED.value(), "OAUTH2_LOGIN_FAILED", "소셜 로그인에 실패했습니다."),
	OAUTH2_PROVIDER_ERROR(HttpStatus.BAD_GATEWAY.value(), "OAUTH2_PROVIDER_ERROR", "소셜 로그인 제공자와의 통신에 실패했습니다."),
	TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED.value(), "TOKEN_EXPIRED", "액세스 토큰이 만료되었습니다."),
	REFRESH_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED.value(), "REFRESH_TOKEN_EXPIRED", "인증 정보가 만료되었습니다. 다시 로그인해주세요."),
	INVALID_TOKEN(HttpStatus.UNAUTHORIZED.value(), "INVALID_TOKEN", "유효하지 않은 토큰입니다."),
	TOKEN_MISMATCH(HttpStatus.UNAUTHORIZED.value(), "TOKEN_MISMATCH", "저장된 토큰 정보와 일치하지 않습니다."),
	TOKEN_BLACKLISTED(HttpStatus.UNAUTHORIZED.value(), "TOKEN_BLACKLISTED", "로그아웃된 토큰입니다."),

	// member
	MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND.value(), "MEMBER_NOT_FOUND", "존재하지 않는 회원입니다."),
	EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT.value(), "EMAIL_ALREADY_EXISTS", "이미 사용 중인 이메일입니다."),

	// game session
	INVALID_GENDER(HttpStatus.BAD_REQUEST.value(), "INVALID_GENDER", "유효하지 않은 성별 값입니다."),
	INVALID_SESSION_NICKNAME(HttpStatus.BAD_REQUEST.value(), "INVALID_SESSION_NICKNAME", "유효하지 않은 닉네임 값입니다."),
	INVALID_SESSION_MONTH(HttpStatus.BAD_REQUEST.value(), "INVALID_SESSION_MONTH", "유효하지 않은 월 값입니다."),
	INVALID_SESSION_WEEK(HttpStatus.BAD_REQUEST.value(), "INVALID_SESSION_WEEK", "유효하지 않은 주차 값입니다."),
	SESSION_ALREADY_COMPLETED(HttpStatus.CONFLICT.value(), "SESSION_ALREADY_COMPLETED", "이미 완료된 게임 세션입니다."),
	SESSION_ALREADY_ABANDONED(HttpStatus.CONFLICT.value(), "SESSION_ALREADY_ABANDONED", "이미 포기된 게임 세션입니다."),
	INVALID_SESSION_STATUS_TRANSITION(HttpStatus.CONFLICT.value(), "INVALID_SESSION_STATUS_TRANSITION",
		"허용되지 않는 게임 세션 상태 전이입니다."),
	INVALID_EPISODE_MONTH(HttpStatus.BAD_REQUEST.value(), "INVALID_EPISODE_MONTH", "유효하지 않은 에피소드 월 값입니다."),
	INVALID_EPISODE_WEEK(HttpStatus.BAD_REQUEST.value(), "INVALID_EPISODE_WEEK", "유효하지 않은 에피소드 주차 값입니다."),
	INVALID_EPISODE_TYPE(HttpStatus.BAD_REQUEST.value(), "INVALID_EPISODE_TYPE", "유효하지 않은 에피소드 타입입니다."),

	// game session
	SESSION_NOT_FOUND(HttpStatus.NOT_FOUND.value(), "SESSION_NOT_FOUND", "게임 세션을 찾을 수 없습니다."),
	SESSION_ACCESS_DENIED(HttpStatus.FORBIDDEN.value(), "SESSION_ACCESS_DENIED", "본인의 세션이 아닙니다."),
	SESSION_NOT_ACTIVE(HttpStatus.CONFLICT.value(), "SESSION_NOT_ACTIVE", "종료되었거나 포기한 세션입니다."),
	INVALID_SAVE_POINT(HttpStatus.BAD_REQUEST.value(), "INVALID_SAVE_POINT", "현재 진행 위치와 세이브 포인트 요청이 일치하지 않습니다."),

	// episode
	INVALID_EPISODE_PROGRESS(HttpStatus.BAD_REQUEST.value(), "INVALID_EPISODE_PROGRESS",
		"현재 진행 위치와 요청 month/week가 일치하지 않습니다."),
	EPISODE_NOT_FOUND(HttpStatus.NOT_FOUND.value(), "EPISODE_NOT_FOUND", "에피소드를 찾을 수 없습니다."),
	EPISODE_NOT_CURRENT(HttpStatus.CONFLICT.value(), "EPISODE_NOT_CURRENT", "현재 진행 중인 에피소드가 아닙니다."),
	EPISODE_TYPE_MISMATCH(HttpStatus.BAD_REQUEST.value(), "EPISODE_TYPE_MISMATCH", "퀴즈 에피소드가 아닙니다."),
	CHOICE_NOT_FOUND(HttpStatus.NOT_FOUND.value(), "CHOICE_NOT_FOUND", "선택지를 찾을 수 없습니다."),
	ALREADY_ANSWERED(HttpStatus.CONFLICT.value(), "ALREADY_ANSWERED", "이미 선택한 에피소드입니다."),
	INVALID_CHOICE_FOR_EPISODE(HttpStatus.BAD_REQUEST.value(), "INVALID_CHOICE_FOR_EPISODE", "해당 에피소드의 선택지가 아닙니다."),

	// report
	REPORT_ALREADY_EXISTS(HttpStatus.CONFLICT.value(), "REPORT_ALREADY_EXISTS", "이미 생성된 보고서가 존재합니다."),
	REPORT_GENERATION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR.value(), "REPORT_GENERATION_FAILED",
		"AI 보고서 생성에 실패했습니다. 잠시 후 다시 시도해주세요."),
	SESSION_NOT_COMPLETED(HttpStatus.CONFLICT.value(), "SESSION_NOT_COMPLETED", "완료된 세션이 아닙니다."),
	AI_SERVER_ERROR(HttpStatus.BAD_GATEWAY.value(), "AI_SERVER_ERROR", "AI 서버와의 통신에 실패했습니다."),
	REPORT_NOT_FOUND(HttpStatus.NOT_FOUND.value(), "REPORT_NOT_FOUND", "보고서를 찾을 수 없습니다."),

	// quiz
	QUESTION_NOT_FOUND(HttpStatus.NOT_FOUND.value(), "QUESTION_NOT_FOUND", "존재하지 않는 문항입니다."),
	QUESTION_NOT_IN_EPISODE(HttpStatus.BAD_REQUEST.value(), "QUESTION_NOT_IN_EPISODE", "해당 에피소드에 속하지 않는 문항입니다."),
	INVALID_CHOICE_FOR_QUESTION(HttpStatus.BAD_REQUEST.value(), "INVALID_CHOICE_FOR_QUESTION", "해당 문항에 속하지 않는 보기입니다."),

	// system
	INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST.value(), "INVALID_INPUT_VALUE", "잘못된 값의 파라미터입니다."),
	INVALID_TYPE_VALUE(HttpStatus.BAD_REQUEST.value(), "INVALID_TYPE_VALUE", "잘못된 타입의 파라미터 값이 전달되었습니다."),
	MISSING_PARAMETER(HttpStatus.BAD_REQUEST.value(), "MISSING_PARAMETER", "요청 파라미터가 누락되었습니다."),
	MISSING_COOKIE(HttpStatus.BAD_REQUEST.value(), "MISSING_COOKIE", "필수 쿠키가 누락되었습니다."),

	ACCESS_DENIED(HttpStatus.FORBIDDEN.value(), "ACCESS_DENIED", "접근 권한이 없습니다."),

	API_NOT_FOUND(HttpStatus.NOT_FOUND.value(), "API_NOT_FOUND", "요청하신 API를 찾을 수 없습니다."),
	RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND.value(), "RESOURCE_NOT_FOUND", "지원하지 않는 리소스 요청입니다."),

	METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED.value(), "METHOD_NOT_ALLOWED", "지원하지 않는 HTTP 메서드입니다."),

	INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR.value(), "INTERNAL_SERVER_ERROR", "서버 내부 오류가 발생했습니다.");

	private final int status;
	private final String code;
	private final String message;
}
