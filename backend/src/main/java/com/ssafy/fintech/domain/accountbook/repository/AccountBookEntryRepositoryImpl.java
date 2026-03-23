package com.ssafy.fintech.domain.accountbook.repository;

import java.util.List;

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
}
