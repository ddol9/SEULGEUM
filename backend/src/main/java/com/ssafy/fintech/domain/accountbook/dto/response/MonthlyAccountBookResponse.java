package com.ssafy.fintech.domain.accountbook.dto.response;

import java.util.List;

public record MonthlyAccountBookResponse(
	int month,
	int currentBalance,
	int totalIncome,
	int totalExpense,
	List<AccountBookEntryResponse> entries) {

	public static MonthlyAccountBookResponse of(
		int month,
		int currentBalance,
		int totalIncome,
		int totalExpense,
		List<AccountBookEntryResponse> entries) {
		return new MonthlyAccountBookResponse(month, currentBalance, totalIncome, totalExpense, entries);
	}
}
