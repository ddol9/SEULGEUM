package com.ssafy.fintech.domain.accountbook.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ssafy.fintech.domain.accountbook.entity.AccountBookEntry;
import com.ssafy.fintech.domain.accountbook.entity.enums.AccountBookEntryType;

public record AccountBookEntryResponse(
	UUID entryId,
	AccountBookEntryType entryType,
	String title,
	String description,
	int amount,
	LocalDateTime occurredAt) {

	public static AccountBookEntryResponse of(AccountBookEntry entry, String title) {
		return new AccountBookEntryResponse(
			entry.getId(),
			entry.getEntryType(),
			title,
			entry.getDescription(),
			entry.getAmount(),
			entry.getCreatedAt());
	}
}
