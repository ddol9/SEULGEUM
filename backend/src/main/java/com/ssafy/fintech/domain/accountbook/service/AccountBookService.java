package com.ssafy.fintech.domain.accountbook.service;

import java.util.UUID;

import com.ssafy.fintech.domain.accountbook.dto.response.MonthlyAccountBookResponse;

public interface AccountBookService {

	MonthlyAccountBookResponse getMonthlyAccountBook(UUID memberId, UUID sessionId, int month);
}
