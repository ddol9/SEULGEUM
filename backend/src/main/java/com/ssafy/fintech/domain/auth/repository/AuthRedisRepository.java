package com.ssafy.fintech.domain.auth.repository;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AuthRedisRepository {

	private static final String AUTH_CODE_PREFIX = "AUTH_CODE:";
	private static final String REFRESH_TOKEN_PREFIX = "RT:";
	private static final String BLACKLIST_PREFIX = "BL:";

	private static final long AUTH_CODE_TTL_SECONDS = 30;

	private final StringRedisTemplate redisTemplate;

	// AUTH_CODE
	public void saveAuthCode(String authCode, String memberId) {
		redisTemplate.opsForValue().set(AUTH_CODE_PREFIX + authCode, memberId, AUTH_CODE_TTL_SECONDS, TimeUnit.SECONDS);
	}

	public Optional<String> findMemberIdByAuthCode(String authCode) {
		return Optional.ofNullable(redisTemplate.opsForValue().get(AUTH_CODE_PREFIX + authCode));
	}

	public void deleteAuthCode(String authCode) {
		redisTemplate.delete(AUTH_CODE_PREFIX + authCode);
	}

	// RT (Refresh Token)
	public void saveRefreshToken(String memberId, String refreshToken, long expirationMs) {
		redisTemplate.opsForValue()
			.set(REFRESH_TOKEN_PREFIX + memberId, refreshToken, expirationMs, TimeUnit.MILLISECONDS);
	}

	public Optional<String> findRefreshToken(String memberId) {
		return Optional.ofNullable(redisTemplate.opsForValue().get(REFRESH_TOKEN_PREFIX + memberId));
	}

	public void deleteRefreshToken(String memberId) {
		redisTemplate.delete(REFRESH_TOKEN_PREFIX + memberId);
	}

	// BL (Blacklist)
	public void saveBlacklist(String accessToken, long remainingSeconds) {
		redisTemplate.opsForValue().set(BLACKLIST_PREFIX + accessToken, "1", remainingSeconds, TimeUnit.SECONDS);
	}

	public boolean isBlacklisted(String accessToken) {
		return Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + accessToken));
	}
}
