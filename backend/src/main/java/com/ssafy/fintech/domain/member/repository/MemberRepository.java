package com.ssafy.fintech.domain.member.repository;

import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.member.entity.Member;
import com.ssafy.fintech.domain.member.entity.enums.Provider;

public interface MemberRepository {

	Member save(Member member);

	Optional<Member> findById(UUID id);

	Optional<Member> findByIdForUpdate(UUID id);

	Optional<Member> findByProviderAndProviderId(Provider provider, String providerId);
}
