package com.ssafy.fintech.domain.accountbook.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.accountbook.dto.response.AccountBookEntryResponse;
import com.ssafy.fintech.domain.accountbook.dto.response.MonthlyAccountBookResponse;
import com.ssafy.fintech.domain.accountbook.entity.AccountBookEntry;
import com.ssafy.fintech.domain.accountbook.repository.AccountBookEntryRepository;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.repository.GameSessionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountBookServiceImpl implements AccountBookService {

	private final GameSessionRepository gameSessionRepository;
	private final AccountBookEntryRepository accountBookEntryRepository;

	@Override
	public MonthlyAccountBookResponse getMonthlyAccountBook(UUID memberId, UUID sessionId, int month) {
		validateMonth(month);

		GameSession session = gameSessionRepository.findById(sessionId)
			.orElseThrow(() -> new BusinessException(SESSION_NOT_FOUND));

		if (!session.getMemberId().equals(memberId)) {
			throw new BusinessException(SESSION_ACCESS_DENIED);
		}

		List<AccountBookEntry> monthlyEntries = accountBookEntryRepository
			.findAllBySessionIdAndMonthOrderByCreatedAtAsc(sessionId, month);

		List<AccountBookEntryResponse> entries = monthlyEntries.stream()
			.map(entry -> AccountBookEntryResponse.of(entry, entry.getTitle()))
			.toList();

		int totalIncome = monthlyEntries.stream()
			.mapToInt(AccountBookEntry::getAmount)
			.filter(amount -> amount > 0)
			.sum();

		int totalExpense = monthlyEntries.stream()
			.mapToInt(AccountBookEntry::getAmount)
			.filter(amount -> amount < 0)
			.sum();

		int currentBalance = session.getBalance();

		return MonthlyAccountBookResponse.of(month, currentBalance, totalIncome, totalExpense, entries);
	}

	private void validateMonth(int month) {
		if (month < 1 || month > 6) {
			throw new BusinessException(INVALID_SESSION_MONTH);
		}
	}
}
