package com.ssafy.fintech.domain.member.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.common.exception.value.ErrorCode;
import com.ssafy.fintech.domain.member.dto.response.MemberDto;
import com.ssafy.fintech.domain.member.entity.Member;
import com.ssafy.fintech.domain.member.repository.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

	private final MemberRepository memberRepository;

	@Override
	@Transactional(readOnly = true)
	public MemberDto getMyInfo(UUID memberId) {
		Member member = memberRepository.findById(memberId)
			.orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
		return MemberDto.from(member);
	}
}
