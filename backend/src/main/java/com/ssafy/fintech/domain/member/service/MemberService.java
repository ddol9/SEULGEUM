package com.ssafy.fintech.domain.member.service;

import java.util.UUID;

import com.ssafy.fintech.domain.member.dto.response.MemberDto;

public interface MemberService {

	MemberDto getMyInfo(UUID memberId);
}
