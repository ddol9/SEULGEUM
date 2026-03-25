package com.ssafy.fintech.common.response;

import static org.springframework.http.HttpStatus.*;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Response<T> {
	private int status;
	private String message;
	private T data;

	public static <T> ResponseEntity<Response<T>> ok(String message, T data) {
		return ResponseEntity
			.ok(new Response<>(OK.value(), message, data));
	}

	public static ResponseEntity<Response<Map<String, Object>>> ok(String message) {
		return ResponseEntity.ok(new Response<>(OK.value(), message, Map.of()));
	}

	public static <T> ResponseEntity<Response<T>> create(String message, T data) {
		return ResponseEntity
			.status(CREATED)
			.body(new Response<>(CREATED.value(), message, data));
	}

	public static ResponseEntity<Response<Map<String, Object>>> create(String message) {
		return ResponseEntity
			.status(CREATED)
			.body(new Response<>(CREATED.value(), message, Map.of()));
	}

	public static <T> ResponseEntity<Response<T>> accepted(String message, T data) {
		return ResponseEntity
			.status(ACCEPTED)
			.body(new Response<>(ACCEPTED.value(), message, data));
	}
}
