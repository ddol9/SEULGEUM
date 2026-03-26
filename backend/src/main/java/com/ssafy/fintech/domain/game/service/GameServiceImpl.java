package com.ssafy.fintech.domain.game.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.accountbook.entity.AccountBookEntry;
import com.ssafy.fintech.domain.accountbook.entity.enums.AccountBookEntryType;
import com.ssafy.fintech.domain.accountbook.repository.AccountBookEntryRepository;
import com.ssafy.fintech.domain.episode.dto.response.CachedStoryAnswerDto;
import com.ssafy.fintech.domain.episode.dto.response.PrologueEpisodeResult;
import com.ssafy.fintech.domain.episode.dto.response.SceneDto;
import com.ssafy.fintech.domain.episode.entity.Dialogue;
import com.ssafy.fintech.domain.episode.entity.Episode;
import com.ssafy.fintech.domain.episode.entity.EpisodeAsset;
import com.ssafy.fintech.domain.episode.entity.EpisodeFixedEvent;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeFixedEventType;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;
import com.ssafy.fintech.domain.episode.repository.DialogueRepository;
import com.ssafy.fintech.domain.episode.repository.EpisodeAssetRepository;
import com.ssafy.fintech.domain.episode.repository.EpisodeFixedEventRepository;
import com.ssafy.fintech.domain.episode.repository.EpisodeRepository;
import com.ssafy.fintech.domain.episode.service.EpisodeCacheService;
import com.ssafy.fintech.domain.game.dto.request.CreateSessionRequest;
import com.ssafy.fintech.domain.game.dto.response.ActiveSessionDetailResponse;
import com.ssafy.fintech.domain.game.dto.response.CreateSessionResponse;
import com.ssafy.fintech.domain.game.dto.response.SavePointResponse;
import com.ssafy.fintech.domain.game.dto.response.SessionSummaryResponse;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.SessionQuizAnswer;
import com.ssafy.fintech.domain.game.entity.SessionStoryAnswer;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;
import com.ssafy.fintech.domain.game.entity.enums.Gender;
import com.ssafy.fintech.domain.game.repository.GameSessionRepository;
import com.ssafy.fintech.domain.game.repository.SessionQuizAnswerRepository;
import com.ssafy.fintech.domain.game.repository.SessionStoryAnswerRepository;
import com.ssafy.fintech.domain.member.repository.MemberRepository;
import com.ssafy.fintech.domain.quiz.dto.response.CachedQuizAnswerDto;
import com.ssafy.fintech.domain.quiz.service.QuizCacheService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GameServiceImpl implements GameService {

	private static final int LAST_MONTH = 6;
	private static final int LAST_WEEK = 4;
	private static final int PROLOGUE_MONTH = 1;
	private static final int PROLOGUE_WEEK = 0;
	private static final int QUIZ_BONUS_PER_CORRECT = 50_000;

	private final GameSessionRepository gameSessionRepository;
	private final MemberRepository memberRepository;
	private final EpisodeRepository episodeRepository;
	private final EpisodeAssetRepository episodeAssetRepository;
	private final DialogueRepository dialogueRepository;
	private final EpisodeFixedEventRepository episodeFixedEventRepository;
	private final SessionStoryAnswerRepository sessionStoryAnswerRepository;
	private final SessionQuizAnswerRepository sessionQuizAnswerRepository;
	private final AccountBookEntryRepository accountBookEntryRepository;
	private final EpisodeCacheService episodeCacheService;
	private final QuizCacheService quizCacheService;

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
		return CreateSessionResponse.of(savedGameSession, createPrologue(savedGameSession.getNickname()));
	}

	@Override
	@Transactional
	public SavePointResponse savePoint(UUID memberId, UUID sessionId) {
		GameSession session = gameSessionRepository.findById(sessionId)
			.orElseThrow(() -> new BusinessException(SESSION_NOT_FOUND));

		if (!session.getMemberId().equals(memberId)) {
			throw new BusinessException(SESSION_ACCESS_DENIED);
		}

		if (session.getStatus() != GameSessionStatus.IN_PROGRESS) {
			throw new BusinessException(SESSION_NOT_ACTIVE);
		}

		int month = session.getCurrentMonth();
		int week = session.getCurrentWeek();

		int finalBalance;
		if (week == 0) {
			finalBalance = flushQuizWeek(sessionId, session, month);
		} else if (week <= 3) {
			finalBalance = flushStoryWeek(sessionId, session, month, week);
		} else {
			// week == 4 (seminar): 잔액 변동 없음
			finalBalance = session.getBalance();
		}

		int balanceDelta = finalBalance - session.getBalance();
		session.applyBalanceDelta(balanceDelta);

		NextProgress next = NextProgress.from(month, week);
		if (next.month() == null) {
			session.complete();
			return new SavePointResponse(finalBalance, balanceDelta, month, week, null, null);
		}

		session.advanceTo(next.month(), next.week());
		return new SavePointResponse(finalBalance, balanceDelta, month, week, next.month(), next.week());
	}

	/**
	 * week=0 (퀴즈) flush:
	 * 1. Redis 퀴즈 답안 → session_quiz_answers batch INSERT
	 * 2. 정답 수 × 50,000 퀴즈 보너스 계산
	 * 3. 퀴즈 에피소드 고정 이벤트 적용
	 * 4. finalBalance = DB 잔액 + 퀴즈 보너스 + 고정 이벤트 delta
	 */
	private int flushQuizWeek(UUID sessionId, GameSession session, int month) {
		List<CachedQuizAnswerDto> quizAnswers = quizCacheService.getQuizAnswers(sessionId);

		if (!quizAnswers.isEmpty()) {
			List<SessionQuizAnswer> entities = quizAnswers.stream()
				.map(dto -> SessionQuizAnswer.builder()
					.sessionId(sessionId)
					.questionId(dto.questionId())
					.choiceId(dto.choiceId())
					.build())
				.toList();
			sessionQuizAnswerRepository.saveAll(entities);
		}

		int quizBonus = (int)quizAnswers.stream().filter(CachedQuizAnswerDto::isCorrect).count()
			* QUIZ_BONUS_PER_CORRECT;

		int fixedBalanceDelta = 0;
		List<AccountBookEntry> accountBookEntries = new ArrayList<>();
		List<Episode> episodes = episodeRepository.findByMonthAndWeek(month, 0);

		if (!episodes.isEmpty()) {
			Episode episode = episodes.get(0);
			List<EpisodeFixedEvent> fixedEvents = episodeFixedEventRepository.findByEpisodeIdIn(
				List.of(episode.getId()));

			for (EpisodeFixedEvent event : fixedEvents) {
				fixedBalanceDelta += event.getAmount();
				accountBookEntries.add(AccountBookEntry.builder()
					.sessionId(sessionId)
					.episodeId(episode.getId())
					.month(month)
					.week(0)
					.entryType(toEntryType(event.getEntryType()))
					.title(event.getTitle())
					.description(event.getDescription())
					.amount(event.getAmount())
					.build());
			}
		}

		if (!accountBookEntries.isEmpty()) {
			accountBookEntryRepository.saveAll(accountBookEntries);
		}

		quizCacheService.clearSession(sessionId);

		log.info("[SavePoint] week=0 flush 완료 - sessionId={}, quizBonus={}, fixedDelta={}",
			sessionId, quizBonus, fixedBalanceDelta);

		return session.getBalance() + quizBonus + fixedBalanceDelta;
	}

	/**
	 * week=1~3 (스토리) flush:
	 * 1. Redis 스토리 답안 → session_story_answers batch INSERT
	 * 2. 스토리 선택 AccountBookEntry (CHOICE) 생성
	 * 3. 고정 이벤트 AccountBookEntry + 잔액 적용
	 * 4. finalBalance = Redis 잔액 + 고정 이벤트 delta
	 */
	private int flushStoryWeek(UUID sessionId, GameSession session, int month, int week) {
		List<CachedStoryAnswerDto> storyAnswers = episodeCacheService.getAnswers(sessionId);

		if (!storyAnswers.isEmpty()) {
			List<SessionStoryAnswer> entities = storyAnswers.stream()
				.map(dto -> SessionStoryAnswer.builder()
					.sessionId(sessionId)
					.episodeId(dto.episodeId())
					.choiceId(dto.choiceId())
					.build())
				.toList();
			sessionStoryAnswerRepository.saveAll(entities);
		}

		List<AccountBookEntry> accountBookEntries = new ArrayList<>();
		List<Episode> episodes = episodeRepository.findByMonthAndWeek(month, week);
		Map<UUID, Episode> episodesById = episodes.stream()
			.collect(Collectors.toMap(Episode::getId, Function.identity()));

		for (CachedStoryAnswerDto dto : storyAnswers) {
			Episode episode = episodesById.get(dto.episodeId());
			accountBookEntries.add(AccountBookEntry.builder()
				.sessionId(sessionId)
				.episodeId(dto.episodeId())
				.month(month)
				.week(week)
				.entryType(AccountBookEntryType.CHOICE)
				.title(episode != null ? episode.getTitle() : "선택지 소비")
				.description(dto.description())
				.amount(dto.balanceDelta())
				.build());
		}

		int fixedBalanceDelta = 0;

		if (!episodes.isEmpty()) {
			List<UUID> episodeIds = episodes.stream().map(Episode::getId).toList();
			List<EpisodeFixedEvent> fixedEvents = episodeFixedEventRepository.findByEpisodeIdIn(episodeIds);

			for (EpisodeFixedEvent event : fixedEvents) {
				fixedBalanceDelta += event.getAmount();

				accountBookEntries.add(AccountBookEntry.builder()
					.sessionId(sessionId)
					.episodeId(event.getEpisodeId())
					.month(month)
					.week(week)
					.entryType(toEntryType(event.getEntryType()))
					.title(event.getTitle())
					.description(event.getDescription())
					.amount(event.getAmount())
					.build());
			}
		}

		if (!accountBookEntries.isEmpty()) {
			accountBookEntryRepository.saveAll(accountBookEntries);
		}

		int redisBalance = episodeCacheService.getOrInitBalance(sessionId, session.getBalance());
		episodeCacheService.clearSession(sessionId);

		log.info("[SavePoint] week={} flush 완료 - sessionId={}, redisBalance={}, fixedDelta={}",
			week, sessionId, redisBalance, fixedBalanceDelta);

		return redisBalance + fixedBalanceDelta;
	}

	private AccountBookEntryType toEntryType(EpisodeFixedEventType type) {
		return switch (type) {
			case FIXED_EXPENSE -> AccountBookEntryType.FIXED_EXPENSE;
			case INCOME -> AccountBookEntryType.INCOME;
			case ADJUSTMENT -> AccountBookEntryType.ADJUSTMENT;
		};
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

	private PrologueEpisodeResult createPrologue(String nickname) {
		Episode prologueEpisode = episodeRepository
			.findByMonthAndWeekAndEpisodeType(PROLOGUE_MONTH, PROLOGUE_WEEK, EpisodeType.PROLOGUE)
			.orElseThrow(() -> new BusinessException(EPISODE_NOT_FOUND));

		List<EpisodeAsset> assets = episodeAssetRepository.findByEpisodeIdOrderBySceneOrder(prologueEpisode.getId());
		List<SceneDto> scenes = assets.stream()
			.map(asset -> toPrologueScene(asset, nickname))
			.toList();

		return new PrologueEpisodeResult(prologueEpisode.getId(), prologueEpisode.getTitle(), scenes);
	}

	private SceneDto toPrologueScene(EpisodeAsset episodeAsset, String nickname) {
		List<Dialogue> dialogues = dialogueRepository
			.findByEpisodeAssetIdOrderByOrderIndex(episodeAsset.getId())
			.stream()
			.toList();

		return SceneDto.ofPrologue(episodeAsset, dialogues, nickname);
	}

	private record NextProgress(Integer month, Integer week) {
		private static NextProgress from(int currentMonth, int currentWeek) {
			if (currentWeek < LAST_WEEK) {
				return new NextProgress(currentMonth, currentWeek + 1);
			}
			if (currentMonth < LAST_MONTH) {
				return new NextProgress(currentMonth + 1, 0);
			}
			return new NextProgress(null, null);
		}
	}
}
