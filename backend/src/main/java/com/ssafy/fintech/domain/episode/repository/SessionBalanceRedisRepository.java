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

	public void initBalance(String balanceKey, int balance) {
		redisTemplate.opsForValue().set(balanceKey, String.valueOf(balance), TTL_SECONDS, TimeUnit.SECONDS);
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
