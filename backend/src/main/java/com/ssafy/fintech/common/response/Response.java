package com.ssafy.fintech.common.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.springframework.http.HttpStatus.*;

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
		return ResponseEntity.
			ok(new Response<>(OK.value(), message, Map.of()));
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
}
