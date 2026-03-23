package com.ssafy.fintech.domain.member.repository;

import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ssafy.fintech.domain.member.entity.Member;
import com.ssafy.fintech.domain.member.entity.enums.Provider;

public interface MemberJpaRepository extends JpaRepository<Member, UUID> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select member from Member member where member.id = :id")
	Optional<Member> findByIdForUpdate(@Param("id")
	UUID id);

	Optional<Member> findByProviderAndProviderId(Provider provider, String providerId);
}
