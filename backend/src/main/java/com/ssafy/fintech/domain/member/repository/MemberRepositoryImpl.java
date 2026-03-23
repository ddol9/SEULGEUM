package com.ssafy.fintech.domain.member.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.member.entity.Member;
import com.ssafy.fintech.domain.member.entity.enums.Provider;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class MemberRepositoryImpl implements MemberRepository {

	private final MemberJpaRepository memberJpaRepository;
	private final MemberDslRepository memberDslRepository;

	@Override
	public Member save(Member member) {
		return memberJpaRepository.save(member);
	}

	@Override
	public Optional<Member> findById(UUID id) {
		return memberJpaRepository.findById(id);
	}

	@Override
	public Optional<Member> findByIdForUpdate(UUID id) {
		return memberJpaRepository.findByIdForUpdate(id);
	}

	@Override
	public Optional<Member> findByProviderAndProviderId(Provider provider, String providerId) {
		return memberJpaRepository.findByProviderAndProviderId(provider, providerId);
	}
}
