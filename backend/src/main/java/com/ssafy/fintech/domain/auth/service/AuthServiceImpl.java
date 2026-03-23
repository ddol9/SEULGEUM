package com.ssafy.fintech.domain.auth.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.fintech.common.auth.util.JwtProvider;
import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.auth.dto.request.TokenRequest;
import com.ssafy.fintech.domain.auth.dto.response.AccessTokenResponse;
import com.ssafy.fintech.domain.auth.dto.response.TokenResponse;
import com.ssafy.fintech.domain.auth.repository.AuthRedisRepository;
import com.ssafy.fintech.domain.member.entity.Member;
import com.ssafy.fintech.domain.member.repository.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

	private final AuthRedisRepository authRedisRepository;
	private final JwtProvider jwtProvider;
	private final MemberRepository memberRepository;

	@Override
	public TokenResponse exchangeAuthCode(TokenRequest request) {
		String memberIdStr = authRedisRepository.findMemberIdByAuthCode(request.code())
			.orElseThrow(() -> new BusinessException(INVALID_AUTH_CODE));

		authRedisRepository.deleteAuthCode(request.code());

		UUID memberId = UUID.fromString(memberIdStr);
		Member member = memberRepository.findById(memberId)
			.orElseThrow(() -> new BusinessException(MEMBER_NOT_FOUND));

		String accessToken = jwtProvider.generateAccessToken(memberId);
		String refreshToken = authRedisRepository.findRefreshToken(memberId.toString()).orElse(null);

		return new TokenResponse(accessToken, memberId, member.getName(), member.getEmail(), false, refreshToken);
	}

	@Override
	public AccessTokenResponse reissue(String refreshToken) {
		UUID memberId = jwtProvider.extractMemberIdFromRefreshToken(refreshToken);

		String stored = authRedisRepository.findRefreshToken(memberId.toString())
			.orElseThrow(() -> new BusinessException(REFRESH_TOKEN_EXPIRED));

		if (!stored.equals(refreshToken)) {
			throw new BusinessException(TOKEN_MISMATCH);
		}

		return new AccessTokenResponse(jwtProvider.generateAccessToken(memberId));
	}

	@Override
	public void logout(UUID memberId, String accessToken) {
		authRedisRepository.deleteRefreshToken(memberId.toString());
		if (accessToken == null)
			return;
		long remainingSeconds = jwtProvider.getRemainingExpirySeconds(accessToken);
		if (remainingSeconds > 0) {
			authRedisRepository.saveBlacklist(accessToken, remainingSeconds);
		}
	}
}
