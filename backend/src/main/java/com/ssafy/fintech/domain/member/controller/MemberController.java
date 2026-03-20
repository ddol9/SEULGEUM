package com.ssafy.fintech.domain.member.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.fintech.common.auth.annotation.Login;
import com.ssafy.fintech.common.response.Response;
import com.ssafy.fintech.domain.member.dto.response.MemberDto;
import com.ssafy.fintech.domain.member.service.MemberService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/members")
@RequiredArgsConstructor
public class MemberController implements MemberControllerDocs {

	private final MemberService memberService;

	@GetMapping("/me")
	@Override
	public ResponseEntity<Response<MemberDto>> getMyInfo(@Login
	UUID memberId) {
		MemberDto memberDto = memberService.getMyInfo(memberId);
		return Response.ok("회원 정보 조회 성공", memberDto);
	}
}
