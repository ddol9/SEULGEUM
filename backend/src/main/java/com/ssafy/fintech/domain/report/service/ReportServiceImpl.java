package com.ssafy.fintech.domain.report.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.episode.entity.Episode;
import com.ssafy.fintech.domain.episode.entity.StoryChoiceOption;
import com.ssafy.fintech.domain.episode.repository.EpisodeRepository;
import com.ssafy.fintech.domain.episode.repository.StoryChoiceOptionRepository;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.SessionQuizAnswer;
import com.ssafy.fintech.domain.game.entity.SessionStoryAnswer;
import com.ssafy.fintech.domain.game.entity.enums.GameSessionStatus;
import com.ssafy.fintech.domain.game.repository.GameSessionRepository;
import com.ssafy.fintech.domain.game.repository.SessionQuizAnswerRepository;
import com.ssafy.fintech.domain.game.repository.SessionStoryAnswerRepository;
import com.ssafy.fintech.domain.quiz.entity.QuizChoice;
import com.ssafy.fintech.domain.quiz.entity.QuizQuestion;
import com.ssafy.fintech.domain.quiz.repository.QuizChoiceRepository;
import com.ssafy.fintech.domain.quiz.repository.QuizQuestionRepository;
import com.ssafy.fintech.domain.report.dto.queue.QuizSummaryPayload;
import com.ssafy.fintech.domain.report.dto.queue.ReportInputPayload;
import com.ssafy.fintech.domain.report.dto.queue.StoryChoicePayload;
import com.ssafy.fintech.domain.report.dto.queue.WrongQuestionPayload;
import com.ssafy.fintech.domain.report.dto.response.ReportAcceptedResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportDashboardResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportDetailResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportListResponse;
import com.ssafy.fintech.domain.report.entity.DiagnosisReport;
import com.ssafy.fintech.domain.report.entity.enums.EndingGrade;
import com.ssafy.fintech.domain.report.entity.enums.ReportStatus;
import com.ssafy.fintech.domain.report.repository.DiagnosisReportRepository;
import com.ssafy.fintech.domain.report.repository.ReportRedisRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

	private final GameSessionRepository gameSessionRepository;
	private final SessionStoryAnswerRepository sessionStoryAnswerRepository;
	private final SessionQuizAnswerRepository sessionQuizAnswerRepository;
	private final EpisodeRepository episodeRepository;
	private final StoryChoiceOptionRepository storyChoiceOptionRepository;
	private final QuizChoiceRepository quizChoiceRepository;
	private final QuizQuestionRepository quizQuestionRepository;
	private final DiagnosisReportRepository diagnosisReportRepository;
	private final ReportRedisRepository reportRedisRepository;
	private final ObjectMapper objectMapper;

	@Override
	@Transactional
	public ReportAcceptedResponse requestReport(UUID memberId, UUID sessionId) {
		GameSession session = gameSessionRepository.findById(sessionId)
			.orElseThrow(() -> new BusinessException(SESSION_NOT_FOUND));

		if (!session.getMemberId().equals(memberId)) {
			throw new BusinessException(SESSION_ACCESS_DENIED);
		}

		if (session.getStatus() != GameSessionStatus.COMPLETED) {
			throw new BusinessException(SESSION_NOT_COMPLETED);
		}

		Optional<DiagnosisReport> existingReport = diagnosisReportRepository.findBySessionId(sessionId);
		if (existingReport.isPresent()) {
			DiagnosisReport report = existingReport.get();
			if (report.getStatus() == ReportStatus.COMPLETED) {
				throw new BusinessException(REPORT_ALREADY_EXISTS);
			}
			if (report.getStatus() == ReportStatus.FAILED
				|| report.getStatus() == ReportStatus.FAILED_DATA_ERROR) {
				throw new BusinessException(REPORT_GENERATION_FAILED);
			}
			if (report.getStatus() == ReportStatus.FAILED_AI_ERROR) {
				report.resetToPending();
				ReportInputPayload payload = buildInputPayload(sessionId, session, 0);
				String payloadJson = toJson(payload);
				reportRedisRepository.markPending(sessionId, payloadJson);
				reportRedisRepository.pushToInputQueue(payloadJson);
				return ReportAcceptedResponse.of(sessionId);
			}
			return ReportAcceptedResponse.of(sessionId); // PENDING → 처리 중 202
		}

		if (reportRedisRepository.isPending(sessionId)) {
			return ReportAcceptedResponse.of(sessionId);
		}

		ReportInputPayload payload = buildInputPayload(sessionId, session, 0);

		int impulseCount = (int)payload.storyChoices().stream()
			.filter(c -> "IMPULSE".equals(c.reportCategory())).count();
		int fraudCount = (int)payload.storyChoices().stream()
			.filter(c -> "FRAUD".equals(c.reportCategory())).count();
		int financialBehaviorCount = (int)payload.storyChoices().stream()
			.filter(c -> "FINANCIAL".equals(c.reportCategory())).count();
		EndingGrade endingGrade = calculateEndingGrade(payload.finalBalance());

		DiagnosisReport report = DiagnosisReport.builder()
			.sessionId(sessionId)
			.endingGrade(endingGrade)
			.finalBalance(payload.finalBalance())
			.impulseCount(impulseCount)
			.fraudCount(fraudCount)
			.financialBehaviorCount(financialBehaviorCount)
			.build();
		diagnosisReportRepository.save(report);

		String payloadJson = toJson(payload);
		reportRedisRepository.markPending(sessionId, payloadJson);
		reportRedisRepository.pushToInputQueue(payloadJson);

		return ReportAcceptedResponse.of(sessionId);
	}

	@Override
	public ReportListResponse getReports(UUID memberId) {
		List<DiagnosisReport> reports = diagnosisReportRepository
			.findAllCompletedByMemberIdOrderByCreatedAtDesc(memberId)
			.stream()
			.filter(DiagnosisReport::isReadable)
			.toList();
		return ReportListResponse.from(reports);
	}

	@Override
	public ReportDashboardResponse getReportDashboard(UUID memberId) {
		List<DiagnosisReport> reports = diagnosisReportRepository
			.findAllCompletedByMemberIdOrderByCreatedAtDesc(memberId)
			.stream()
			.filter(DiagnosisReport::isReadable)
			.limit(7)
			.sorted((left, right) -> left.getCreatedAt().compareTo(right.getCreatedAt()))
			.toList();
		return ReportDashboardResponse.from(reports);
	}

	@Override
	public Optional<ReportDetailResponse> getReport(UUID memberId, UUID reportId) {
		DiagnosisReport report = diagnosisReportRepository.findById(reportId)
			.orElseThrow(() -> new BusinessException(REPORT_NOT_FOUND));

		GameSession session = gameSessionRepository.findById(report.getSessionId())
			.orElseThrow(() -> new BusinessException(SESSION_NOT_FOUND));

		if (!session.getMemberId().equals(memberId)) {
			throw new BusinessException(SESSION_ACCESS_DENIED);
		}

		if (report.isFailed()) {
			throw new BusinessException(REPORT_GENERATION_FAILED);
		}

		if (!report.isReadable()) {
			return Optional.empty();
		}

		return Optional.of(ReportDetailResponse.from(report));
	}

	private ReportInputPayload buildInputPayload(UUID sessionId, GameSession session, int retryCount) {
		int finalBalance = session.getBalance();

		List<SessionStoryAnswer> storyAnswers = sessionStoryAnswerRepository.findAllBySessionId(sessionId);

		List<UUID> choiceIds = storyAnswers.stream().map(SessionStoryAnswer::getChoiceId).toList();
		List<UUID> episodeIds = storyAnswers.stream().map(SessionStoryAnswer::getEpisodeId).toList();

		Map<UUID, StoryChoiceOption> choiceMap = storyChoiceOptionRepository.findAllById(choiceIds)
			.stream()
			.collect(Collectors.toMap(StoryChoiceOption::getId, Function.identity()));

		Map<UUID, Episode> episodeMap = episodeRepository.findAllById(episodeIds)
			.stream()
			.collect(Collectors.toMap(Episode::getId, Function.identity()));

		List<StoryChoicePayload> storyChoicePayloads = storyAnswers.stream()
			.map(answer -> {
				StoryChoiceOption choice = choiceMap.get(answer.getChoiceId());
				Episode episode = episodeMap.get(answer.getEpisodeId());
				if (choice == null || episode == null) {
					return null;
				}
				return new StoryChoicePayload(
					episode.getEpisodeKey(),
					episode.getTitle(),
					choice.getOptionLabel().name(),
					choice.getDescription(),
					choice.getBalanceDelta(),
					choice.getReportCategory().name());
			})
			.filter(p -> p != null)
			.toList();

		QuizSummaryPayload quizSummary = buildQuizSummaryPayload(sessionId);

		return new ReportInputPayload(
			sessionId.toString(),
			retryCount,
			finalBalance,
			storyChoicePayloads,
			quizSummary);
	}

	private QuizSummaryPayload buildQuizSummaryPayload(UUID sessionId) {
		List<SessionQuizAnswer> quizAnswers = sessionQuizAnswerRepository.findAllBySessionId(sessionId);
		int totalCount = quizAnswers.size();
		if (totalCount == 0) {
			return new QuizSummaryPayload(0, 0, List.of());
		}

		List<UUID> choiceIds = quizAnswers.stream().map(SessionQuizAnswer::getChoiceId).toList();
		Map<UUID, QuizChoice> choiceMap = quizChoiceRepository.findAllById(choiceIds)
			.stream()
			.collect(Collectors.toMap(QuizChoice::getId, Function.identity()));

		int correctCount = (int)choiceIds.stream()
			.filter(id -> {
				QuizChoice c = choiceMap.get(id);
				return c != null && c.isCorrect();
			})
			.count();

		List<UUID> wrongQuestionIds = choiceMap.values().stream()
			.filter(c -> !c.isCorrect())
			.map(QuizChoice::getQuestionId)
			.distinct()
			.toList();

		if (wrongQuestionIds.isEmpty()) {
			return new QuizSummaryPayload(totalCount, correctCount, List.of());
		}

		Map<UUID, QuizQuestion> questionMap = quizQuestionRepository.findAllById(wrongQuestionIds)
			.stream()
			.collect(Collectors.toMap(QuizQuestion::getId, Function.identity()));

		Map<UUID, String> correctAnswerMap = quizChoiceRepository.findByQuestionIdIn(wrongQuestionIds)
			.stream()
			.filter(QuizChoice::isCorrect)
			.collect(Collectors.toMap(QuizChoice::getQuestionId, QuizChoice::getChoiceText));

		List<WrongQuestionPayload> wrongQuestions = wrongQuestionIds.stream()
			.map(qId -> {
				QuizQuestion question = questionMap.get(qId);
				String correctAnswer = correctAnswerMap.get(qId);
				if (question == null || correctAnswer == null) {
					return null;
				}
				return new WrongQuestionPayload(question.getQuestionText(), correctAnswer);
			})
			.filter(p -> p != null)
			.toList();

		return new QuizSummaryPayload(totalCount, correctCount, wrongQuestions);
	}

	private static EndingGrade calculateEndingGrade(int finalBalance) {
		if (finalBalance >= 3_000_000) {
			return EndingGrade.S;
		} else if (finalBalance >= 2_000_000) {
			return EndingGrade.A;
		} else if (finalBalance >= 1_000_000) {
			return EndingGrade.B;
		} else {
			return EndingGrade.F;
		}
	}

	private String toJson(Object obj) {
		try {
			return objectMapper.writeValueAsString(obj);
		} catch (JsonProcessingException e) {
			throw new BusinessException(INTERNAL_SERVER_ERROR);
		}
	}
}
