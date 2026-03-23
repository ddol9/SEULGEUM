package com.ssafy.fintech.common.auth.util;

import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import com.ssafy.fintech.common.auth.config.JwtProperties;
import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.common.exception.value.ErrorCode;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtProvider {

	private final JwtProperties jwtProperties;

	public String generateAccessToken(UUID memberId) {
		return generateToken(memberId.toString(),
			jwtProperties.getAccess().getSecret(),
			jwtProperties.getAccess().getExpiration());
	}

	public String generateRefreshToken(UUID memberId) {
		return generateToken(memberId.toString(),
			jwtProperties.getRefresh().getSecret(),
			jwtProperties.getRefresh().getExpiration());
	}

	private String generateToken(String subject, String secret, long expirationMs) {
		Date now = new Date();
		Date expiredAt = new Date(now.getTime() + expirationMs);
		return Jwts.builder()
			.subject(subject)
			.issuedAt(now)
			.expiration(expiredAt)
			.signWith(getKey(secret))
			.compact();
	}

	public UUID extractMemberId(String token) {
		String subject = parseClaims(token, jwtProperties.getAccess().getSecret()).getSubject();
		return UUID.fromString(subject);
	}

	public long getRemainingExpirySeconds(String token) {
		Claims claims = parseClaims(token, jwtProperties.getAccess().getSecret());
		long remainingMs = claims.getExpiration().getTime() - System.currentTimeMillis();
		return Math.max(0, remainingMs / 1000);
	}

	public UUID extractMemberIdFromRefreshToken(String token) {
		String subject = parseClaims(token, jwtProperties.getRefresh().getSecret()).getSubject();
		return UUID.fromString(subject);
	}

	private Claims parseClaims(String token, String secret) {
		try {
			return Jwts.parser()
				.verifyWith(getKey(secret))
				.build()
				.parseSignedClaims(token)
				.getPayload();
		} catch (ExpiredJwtException e) {
			throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
		} catch (SignatureException | MalformedJwtException | UnsupportedJwtException | IllegalArgumentException e) {
			throw new BusinessException(ErrorCode.INVALID_TOKEN);
		}
	}

	private SecretKey getKey(String secret) {
		return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
	}
}
