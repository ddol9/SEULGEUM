package com.ssafy.fintech.domain.member.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.member.entity.Member;
import com.ssafy.fintech.domain.member.entity.enums.Provider;

public interface MemberJpaRepository extends JpaRepository<Member, UUID> {

	Optional<Member> findByProviderAndProviderId(Provider provider, String providerId);
}
