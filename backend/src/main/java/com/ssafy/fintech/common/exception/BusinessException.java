package com.ssafy.fintech.common.exception;

import com.ssafy.fintech.common.exception.value.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class BusinessException extends RuntimeException {
	private final ErrorCode errorCode;
}
