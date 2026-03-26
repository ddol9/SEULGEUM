package com.ssafy.fintech.domain.report.dto.response;

import java.util.UUID;

public record ReportAcceptedResponse(String sessionId) {

	public static ReportAcceptedResponse of(UUID sessionId) {
		return new ReportAcceptedResponse(sessionId.toString());
	}
}
