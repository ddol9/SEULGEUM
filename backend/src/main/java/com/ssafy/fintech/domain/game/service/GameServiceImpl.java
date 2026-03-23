package com.ssafy.fintech.domain.game.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.episode.entity.enums.SpeakerType;
import com.ssafy.fintech.domain.game.dto.request.CreateSessionRequest;
import com.ssafy.fintech.domain.game.dto.response.ActiveSessionDetailResponse;
import com.ssafy.fintech.domain.game.dto.response.CreateSessionResponse;
import com.ssafy.fintech.domain.game.dto.response.SessionDialogueResponse;
import com.ssafy.fintech.domain.game.dto.response.SessionSummaryResponse;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.Gender;
import com.ssafy.fintech.domain.game.repository.GameSessionRepository;
import com.ssafy.fintech.domain.member.repository.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GameServiceImpl implements GameService {

	private static final int LAST_MONTH = 6;
	private static final int LAST_WEEK = 4;

	private final GameSessionRepository gameSessionRepository;
	private final MemberRepository memberRepository;

	@Override
	public SessionSummaryResponse getSessionSummary(UUID memberId) {
		return gameSessionRepository.findInProgressByMemberId(memberId)
			.map(this::toSessionSummaryResponse)
			.orElseGet(SessionSummaryResponse::empty);
	}

	@Override
	@Transactional
	public CreateSessionResponse createSession(UUID memberId, CreateSessionRequest request) {
		memberRepository.findByIdForUpdate(memberId)
			.orElseThrow(() -> new BusinessException(MEMBER_NOT_FOUND));

		gameSessionRepository.findInProgressByMemberId(memberId)
			.ifPresent(GameSession::abandon);

		Gender gender = parseGender(request.gender());
		GameSession gameSession = GameSession.builder()
			.memberId(memberId)
			.nickname(request.nickname())
			.gender(gender)
			.build();

		GameSession savedGameSession = gameSessionRepository.save(gameSession);
		return CreateSessionResponse.of(savedGameSession, createPrologue());
	}

	private SessionSummaryResponse toSessionSummaryResponse(GameSession gameSession) {
		NextProgress nextProgress = NextProgress.from(gameSession.getCurrentMonth(), gameSession.getCurrentWeek());
		ActiveSessionDetailResponse session = ActiveSessionDetailResponse.of(
			gameSession,
			nextProgress.month(),
			nextProgress.week());
		return SessionSummaryResponse.of(session);
	}

	private Gender parseGender(String gender) {
		try {
			return Gender.valueOf(gender.trim().toUpperCase());
		} catch (IllegalArgumentException | NullPointerException exception) {
			throw new BusinessException(INVALID_GENDER);
		}
	}

	private List<SessionDialogueResponse> createPrologue() {
		return List.of(
			SessionDialogueResponse.of(SpeakerType.SYSTEM, "6개월 후, 노트북을 살 수 있을까요?", null, null, null),
			SessionDialogueResponse.of(SpeakerType.ME, "드디어 첫 월급날이다!", "me_default", "happy", null));
	}

	private record NextProgress(Integer month, Integer week) {
		private static NextProgress from(int currentMonth, int currentWeek) {
			if (currentWeek < LAST_WEEK) {
				return new NextProgress(currentMonth, currentWeek + 1);
			}
			if (currentMonth < LAST_MONTH) {
				return new NextProgress(currentMonth + 1, 1);
			}
			return new NextProgress(null, null);
		}
	}
}
