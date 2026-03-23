package com.ssafy.fintech.domain.member.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ssafy.fintech.domain.member.entity.Member;

public record MemberDto(
	UUID memberId,
	String provider,
	String name,
	String email,
	LocalDateTime createdAt) {

	public static MemberDto from(Member member) {
		return new MemberDto(
			member.getId(),
			member.getProvider().name(),
			member.getName(),
			member.getEmail(),
			member.getCreatedAt());
	}
}
