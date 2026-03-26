package com.ssafy.fintech.domain.accountbook.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.accountbook.entity.AccountBookEntry;

interface AccountBookEntryJpaRepository extends JpaRepository<AccountBookEntry, UUID> {

	List<AccountBookEntry> findAllBySessionIdAndMonthOrderByCreatedAtAsc(UUID sessionId, int month);
}
