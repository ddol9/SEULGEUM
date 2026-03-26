package com.ssafy.fintech.domain.episode.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.episode.dto.request.StoryChoiceRequest;
import com.ssafy.fintech.domain.episode.dto.response.CachedStoryAnswerDto;
import com.ssafy.fintech.domain.episode.dto.response.ChoiceResultResponse;
import com.ssafy.fintech.domain.episode.dto.response.EpisodeResponse;
import com.ssafy.fintech.domain.episode.dto.response.PrologueEpisodeResult;
import com.ssafy.fintech.domain.episode.dto.response.QuizChoiceDto;
import com.ssafy.fintech.domain.episode.dto.response.QuizEpisodeResult;
import com.ssafy.fintech.domain.episode.dto.response.QuizQuestionDto;
import com.ssafy.fintech.domain.episode.dto.response.SceneDto;
import com.ssafy.fintech.domain.episode.dto.response.SeminarEpisodeResult;
import com.ssafy.fintech.domain.episode.dto.response.SeminarSectionResponse;
import com.ssafy.fintech.domain.episode.dto.response.SeminarSlideItemResponse;
import com.ssafy.fintech.domain.episode.dto.response.SeminarSlidePointResponse;
import com.ssafy.fintech.domain.episode.dto.response.StoryChoiceDto;
import com.ssafy.fintech.domain.episode.dto.response.StoryEpisodeResult;
import com.ssafy.fintech.domain.episode.entity.ChoiceResultDialogue;
import com.ssafy.fintech.domain.episode.entity.Dialogue;
import com.ssafy.fintech.domain.episode.entity.Episode;
import com.ssafy.fintech.domain.episode.entity.EpisodeAsset;
import com.ssafy.fintech.domain.episode.entity.Seminar;
import com.ssafy.fintech.domain.episode.entity.SeminarSection;
import com.ssafy.fintech.domain.episode.entity.SeminarSlideItem;
import com.ssafy.fintech.domain.episode.entity.SeminarSlidePoint;
import com.ssafy.fintech.domain.episode.entity.StoryChoiceOption;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;
import com.ssafy.fintech.domain.episode.repository.ChoiceResultDialogueRepository;
import com.ssafy.fintech.domain.episode.repository.DialogueRepository;
import com.ssafy.fintech.domain.episode.repository.EpisodeAssetRepository;
import com.ssafy.fintech.domain.episode.repository.EpisodeRepository;
import com.ssafy.fintech.domain.episode.repository.SeminarRepository;
import com.ssafy.fintech.domain.episode.repository.StoryChoiceOptionRepository;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;
import com.ssafy.fintech.domain.game.entity.enums.Gender;
import com.ssafy.fintech.domain.game.repository.GameSessionRepository;
import com.ssafy.fintech.domain.quiz.entity.QuizChoice;
import com.ssafy.fintech.domain.quiz.entity.QuizQuestion;
import com.ssafy.fintech.domain.quiz.repository.QuizChoiceRepository;
import com.ssafy.fintech.domain.quiz.repository.QuizQuestionRepository;
import com.ssafy.fintech.domain.quiz.service.QuizCacheService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EpisodeServiceImpl implements EpisodeService {

	private final GameSessionRepository gameSessionRepository;
	private final EpisodeRepository episodeRepository;
	private final EpisodeAssetRepository episodeAssetRepository;
	private final DialogueRepository dialogueRepository;
	private final StoryChoiceOptionRepository storyChoiceOptionRepository;
	private final SeminarRepository seminarRepository;
	private final QuizQuestionRepository quizQuestionRepository;
	private final QuizChoiceRepository quizChoiceRepository;
	private final ChoiceResultDialogueRepository choiceResultDialogueRepository;
	private final EpisodeCacheService episodeCacheService;
	private final QuizCacheService quizCacheService;

	@Override
	public EpisodeResponse getEpisode(UUID memberId, UUID sessionId, int month, int week) {
		// 1. 세션 유효성 검증
		GameSession session = gameSessionRepository.findById(sessionId)
			.orElseThrow(() -> new BusinessException(SESSION_NOT_FOUND));

		if (!session.getMemberId().equals(memberId)) {
			throw new BusinessException(SESSION_ACCESS_DENIED);
		}

		if (session.getStatus() != GameSessionStatus.IN_PROGRESS) {
			throw new BusinessException(SESSION_NOT_ACTIVE);
		}

		// 2. 요청 month/week가 세션 진행 위치와 일치하는지 확인
		if (month != session.getCurrentMonth() || week != session.getCurrentWeek()) {
			throw new BusinessException(INVALID_EPISODE_PROGRESS);
		}

		// 3. 에피소드 조회
		List<Episode> episodes = episodeRepository.findByMonthAndWeek(month, week);
		if (episodes.isEmpty()) {
			throw new BusinessException(EPISODE_NOT_FOUND);
		}
		Episode episode = episodes.get(0);

		// 4. 타입별 분기
		Gender gender = session.getGender();
		String nickname = session.getNickname();
		return switch (episode.getEpisodeType()) {
			case PROLOGUE ->
				new EpisodeResponse(EpisodeType.PROLOGUE, buildPrologueResult(episode, nickname, gender));
			case STORY -> new EpisodeResponse(EpisodeType.STORY, buildStoryResult(episode, gender, nickname));
			case QUIZ -> new EpisodeResponse(EpisodeType.QUIZ, buildQuizResult(sessionId, episode));
			case SEMINAR -> new EpisodeResponse(EpisodeType.SEMINAR, buildSeminarResult(episode));
		};
	}

	private PrologueEpisodeResult buildPrologueResult(Episode episode, String nickname, Gender gender) {
		List<EpisodeAsset> assets = episodeAssetRepository.findByEpisodeId(episode.getId())
			.stream()
			.filter(a -> isAssetIncluded(a, gender))
			.toList();

		List<UUID> assetIds = assets.stream().map(EpisodeAsset::getId).toList();
		Map<UUID, List<Dialogue>> dialoguesByAsset = dialogueRepository
			.findByEpisodeAssetIdInOrderByOrderIndex(assetIds)
			.stream()
			.filter(d -> isDialogueIncluded(d, gender))
			.collect(Collectors.groupingBy(Dialogue::getEpisodeAssetId));

		List<SceneDto> scenes = assets.stream()
			.map(asset -> SceneDto.ofPrologue(asset, dialoguesByAsset.getOrDefault(asset.getId(), List.of()), nickname))
			.toList();

		return new PrologueEpisodeResult(episode.getId(), episode.getTitle(), scenes);
	}

	private StoryEpisodeResult buildStoryResult(Episode episode, Gender gender, String nickname) {
		List<EpisodeAsset> assets = episodeAssetRepository.findByEpisodeId(episode.getId())
			.stream()
			.filter(a -> isAssetIncluded(a, gender))
			.toList();

		List<UUID> assetIds = assets.stream().map(EpisodeAsset::getId).toList();
		Map<UUID, List<Dialogue>> dialoguesByAsset = dialogueRepository
			.findByEpisodeAssetIdInOrderByOrderIndex(assetIds)
			.stream()
			.filter(d -> isDialogueIncluded(d, gender))
			.collect(Collectors.groupingBy(Dialogue::getEpisodeAssetId));

		List<SceneDto> scenes = assets.stream()
			.map(asset -> SceneDto.of(asset, dialoguesByAsset.getOrDefault(asset.getId(), List.of()), nickname))
			.toList();

		List<StoryChoiceDto> choices = storyChoiceOptionRepository.findByEpisodeId(episode.getId())
			.stream()
			.map(StoryChoiceDto::from)
			.toList();

		return new StoryEpisodeResult(episode.getId(), episode.getTitle(), scenes, choices);
	}

	private static boolean isAssetIncluded(EpisodeAsset asset, Gender gender) {
		String assetGender = asset.getGender();
		if (assetGender == null)
			return true;
		return assetGender.equals(gender.name());
	}

	private static boolean isDialogueIncluded(Dialogue dialogue, Gender gender) {
		String characterKey = dialogue.getCharacterKey();
		if ("girl_friend".equals(characterKey))
			return gender == Gender.MAN;
		if ("boy_friend".equals(characterKey))
			return gender == Gender.WOMAN;
		return true;
	}

	private static boolean isChoiceDialogueIncluded(ChoiceResultDialogue dialogue, Gender gender) {
		String characterKey = dialogue.getCharacterKey();
		if ("girl_friend".equals(characterKey))
			return gender == Gender.MAN;
		if ("boy_friend".equals(characterKey))
			return gender == Gender.WOMAN;
		return true;
	}

	private QuizEpisodeResult buildQuizResult(UUID sessionId, Episode episode) {
		quizCacheService.clearSession(sessionId);

		List<QuizQuestion> questions = quizQuestionRepository.findByEpisodeId(episode.getId());

		List<UUID> questionIds = questions.stream().map(QuizQuestion::getId).toList();
		Map<UUID, List<QuizChoiceDto>> choicesByQuestionId = quizChoiceRepository.findByQuestionIdIn(questionIds)
			.stream()
			.collect(Collectors.groupingBy(
				QuizChoice::getQuestionId,
				Collectors.mapping(QuizChoiceDto::from, Collectors.toList())));

		List<QuizQuestionDto> questionDtos = questions.stream()
			.map(q -> QuizQuestionDto.of(q, choicesByQuestionId.getOrDefault(q.getId(), List.of())))
			.toList();

		return new QuizEpisodeResult(episode.getId(), episode.getTitle(), questionDtos);
	}

	private SeminarEpisodeResult buildSeminarResult(Episode episode) {
		UUID episodeId = episode.getId();
		Seminar seminar = seminarRepository.findByEpisodeId(episodeId)
			.orElseThrow(() -> new BusinessException(EPISODE_NOT_FOUND));

		List<SeminarSection> sections = seminarRepository.findSectionsByEpisodeId(episodeId);

		List<UUID> sectionIds = sections.stream().map(SeminarSection::getId).toList();
		List<SeminarSlidePoint> slidePoints = sectionIds.isEmpty()
			? List.of() : seminarRepository.findSlidePointsBySectionIds(sectionIds);

		List<UUID> slidePointIds = slidePoints.stream().map(SeminarSlidePoint::getId).toList();
		List<SeminarSlideItem> slideItems = slidePointIds.isEmpty()
			? List.of() : seminarRepository.findSlideItemsBySlidePointIds(slidePointIds);

		Map<UUID, List<SeminarSlideItem>> itemsByPointId = slideItems.stream()
			.collect(Collectors.groupingBy(i -> i.getSlidePoint().getId()));

		Map<UUID, List<SeminarSlidePointResponse>> pointsBySectionId = slidePoints.stream()
			.collect(Collectors.groupingBy(
				sp -> sp.getSection().getId(),
				Collectors.mapping(
					sp -> SeminarSlidePointResponse.from(sp,
						itemsByPointId.getOrDefault(sp.getId(), List.of()).stream()
							.map(SeminarSlideItemResponse::from).toList()),
					Collectors.toList())));

		List<SeminarSectionResponse> sectionResponses = sections.stream()
			.map(s -> SeminarSectionResponse.from(s, pointsBySectionId.getOrDefault(s.getId(), List.of())))
			.toList();

		return new SeminarEpisodeResult(seminar.getEpisodeId(), seminar.getSeminarTitle(),
			seminar.getSummary(), sectionResponses);
	}

	/**
	 * [Write-Behind] 스토리 선택 처리
	 *
	 * DB 쓰기 횟수: 0회 (기존 구조 대비 3회 감소)
	 * - 기존: INSERT session_story_answers + UPDATE game_sessions.balance + INSERT account_book_entries = 3 DB writes
	 * - 변경: Redis HSET(answer) + Redis INCRBY(balance) = 0 DB writes
	 *
	 * 실제 DB 반영은 세이브 포인트에서 일괄 처리됨.
	 */
	@Override
	public ChoiceResultResponse chooseStory(
		UUID memberId,
		UUID sessionId,
		UUID episodeId,
		StoryChoiceRequest request) {

		// 1. 세션 유효성 검증
		GameSession session = gameSessionRepository.findById(sessionId)
			.orElseThrow(() -> new BusinessException(SESSION_NOT_FOUND));

		if (!session.getMemberId().equals(memberId)) {
			throw new BusinessException(SESSION_ACCESS_DENIED);
		}

		if (session.getStatus() != GameSessionStatus.IN_PROGRESS) {
			throw new BusinessException(SESSION_NOT_ACTIVE);
		}

		// 2. 에피소드 존재 확인 및 타입 검증
		Episode episode = episodeRepository.findById(episodeId)
			.orElseThrow(() -> new BusinessException(EPISODE_NOT_FOUND));

		if (episode.getEpisodeType() != EpisodeType.STORY) {
			throw new BusinessException(INVALID_CHOICE_FOR_EPISODE);
		}

		if (episode.getMonth() != session.getCurrentMonth()
			|| episode.getWeek() != session.getCurrentWeek()) {
			throw new BusinessException(EPISODE_NOT_CURRENT);
		}

		// 3. 선택지 존재 확인 후 에피소드 소속 검증 (에러 코드 구분)
		StoryChoiceOption choice = storyChoiceOptionRepository
			.findById(request.choiceId())
			.orElseThrow(() -> new BusinessException(CHOICE_NOT_FOUND));

		if (!choice.getEpisodeId().equals(episodeId)) {
			throw new BusinessException(INVALID_CHOICE_FOR_EPISODE);
		}

		// 4. Redis 잔액 초기화 (첫 선택 시 DB 잔액으로 init, SETNX로 원자적 처리)
		episodeCacheService.getOrInitBalance(sessionId, session.getBalance());

		// 5. [Write-Behind 핵심] 선택 결과 → Redis에 먼저 캐시 (HSETNX로 원자적 중복 방지)
		boolean saved = episodeCacheService.cacheStoryAnswer(
			sessionId,
			episodeId,
			choice.getId(),
			choice.getBalanceDelta(),
			choice.getReportCategory(),
			episode.getEpisodeKey(),
			choice.getDescription());

		if (!saved) {
			// 이탈 후 재시도: Redis에 기존 선택이 남아있는 경우 → 새 선택으로 교체
			CachedStoryAnswerDto existing = episodeCacheService.findAnswer(sessionId, episodeId)
				.orElseThrow(() -> new BusinessException(ALREADY_ANSWERED));
			episodeCacheService.applyBalanceDelta(sessionId, -existing.balanceDelta());
			episodeCacheService.overwriteCachedStoryAnswer(
				sessionId, episodeId, choice.getId(), choice.getBalanceDelta(),
				choice.getReportCategory(), episode.getEpisodeKey(), choice.getDescription());
			log.info("[Write-Behind] 선택 교체 (이탈 후 재시도) - sessionId={}, episodeId={}", sessionId, episodeId);
		}

		// 6. [Write-Behind 핵심] 잔액 변경 → Redis에만 반영, DB 쓰기 없음
		int balanceAfter = episodeCacheService.applyBalanceDelta(sessionId, choice.getBalanceDelta());

		log.info("[Write-Behind] 선택 완료 (DB 쓰기 없음) - sessionId={}, episodeId={}, balanceAfter={}",
			sessionId, episodeId, balanceAfter);

		// 7. 결과 대사 조회 (읽기 전용 DB 쿼리) — gender 기반 필터링
		Gender gender = session.getGender();
		String nickname = session.getNickname();
		List<ChoiceResultDialogue> resultDialogues = choiceResultDialogueRepository
			.findByStoryChoiceOptionIdOrderByOrderIndex(choice.getId())
			.stream()
			.filter(d -> isChoiceDialogueIncluded(d, gender))
			.toList();

		return ChoiceResultResponse.of(choice.getBalanceDelta(), balanceAfter, resultDialogues, nickname);
	}
}
