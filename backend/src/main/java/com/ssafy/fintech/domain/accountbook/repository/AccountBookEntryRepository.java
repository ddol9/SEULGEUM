package com.ssafy.fintech.domain.accountbook.repository;

import java.util.List;

import com.ssafy.fintech.domain.accountbook.entity.AccountBookEntry;

public interface AccountBookEntryRepository {

	void saveAll(List<AccountBookEntry> entries);
}
