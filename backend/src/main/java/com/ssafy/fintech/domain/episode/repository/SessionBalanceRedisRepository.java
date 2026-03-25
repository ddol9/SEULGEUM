package com.ssafy.fintech.domain.episode.repository;

import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class SessionBalanceRedisRepository {

	private final RedisTemplate<String, String> redisTemplate;

	private static final long TTL_SECONDS = 7 * 24 * 60 * 60L;

	public String getBalance(String balanceKey) {
		return redisTemplate.opsForValue().get(balanceKey);
	}

	/**
	 * SETNX로 잔액을 원자적으로 초기화한다.
	 *
	 * @return true = 새로 설정됨, false = 이미 존재함
	 */
	public boolean initBalanceIfAbsent(String balanceKey, int balance) {
		return Boolean.TRUE.equals(
			redisTemplate.opsForValue().setIfAbsent(balanceKey, String.valueOf(balance), TTL_SECONDS,
				TimeUnit.SECONDS));
	}

	public long incrementBalance(String balanceKey, int delta) {
		Long newBalance = redisTemplate.opsForValue().increment(balanceKey, delta);
		redisTemplate.expire(balanceKey, TTL_SECONDS, TimeUnit.SECONDS);
		return newBalance != null ? newBalance : 0L;
	}

	public void deleteBalance(String balanceKey) {
		redisTemplate.delete(balanceKey);
	}
}
