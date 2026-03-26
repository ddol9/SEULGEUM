package com.ssafy.fintech.domain.report.dto.queue;

public record ReportFailedPayload(
	String sessionId,
	String errorCode,
	int retryCount) {
}
