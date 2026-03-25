package com.ssafy.fintech.domain.report.service;

import java.util.UUID;

import com.ssafy.fintech.domain.report.dto.response.ReportAcceptedResponse;

public interface ReportService {

	ReportAcceptedResponse requestReport(UUID memberId, UUID sessionId);
}
