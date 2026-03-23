package com.ssafy.fintech.domain.auth.service;

import java.util.UUID;

import com.ssafy.fintech.domain.auth.dto.request.TokenRequest;
import com.ssafy.fintech.domain.auth.dto.response.AccessTokenResponse;
import com.ssafy.fintech.domain.auth.dto.response.TokenResponse;

public interface AuthService {

	TokenResponse exchangeAuthCode(TokenRequest request);

	AccessTokenResponse reissue(String refreshToken);

	void logout(UUID memberId, String accessToken);
}
