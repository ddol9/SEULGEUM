package com.ssafy.fintech.domain.game.service;

import java.util.UUID;

import com.ssafy.fintech.domain.game.dto.request.CreateSessionRequest;
import com.ssafy.fintech.domain.game.dto.response.CreateSessionResponse;
import com.ssafy.fintech.domain.game.dto.response.SavePointResponse;
import com.ssafy.fintech.domain.game.dto.response.SessionSummaryResponse;

public interface GameService {
	SessionSummaryResponse getSessionSummary(UUID memberId);

	CreateSessionResponse createSession(UUID memberId, CreateSessionRequest request);

	SavePointResponse savePoint(UUID memberId, UUID sessionId);
}
