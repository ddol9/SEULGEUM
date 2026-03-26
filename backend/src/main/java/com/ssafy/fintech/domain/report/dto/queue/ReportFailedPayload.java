package com.ssafy.fintech.domain.report.dto.queue;

import java.util.List;

public record ReportFailedPayload(
	String sessionId,
	String status,
	String errorType,
	List<String> errors) {
}
