package com.ssafy.fintech.domain.accountbook.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.ssafy.fintech.domain.accountbook.entity.AccountBookEntry;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AccountBookEntryRepositoryImpl implements AccountBookEntryRepository {

	private final AccountBookEntryJpaRepository jpaRepository;

	@Override
	public void saveAll(List<AccountBookEntry> entries) {
		jpaRepository.saveAll(entries);
	}

	@Override
	public List<AccountBookEntry> findAllBySessionIdAndMonthOrderByCreatedAtAsc(UUID sessionId, int month) {
		return jpaRepository.findAllBySessionIdAndMonthOrderByCreatedAtAsc(sessionId, month);
	}
}
