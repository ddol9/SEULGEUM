package com.ssafy.fintech.domain.report.service;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.episode.entity.Episode;
import com.ssafy.fintech.domain.episode.entity.StoryChoiceOption;
import com.ssafy.fintech.domain.episode.entity.enums.ChoiceLabel;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;
import com.ssafy.fintech.domain.episode.entity.enums.ReportCategory;
import com.ssafy.fintech.domain.episode.repository.EpisodeRepository;
import com.ssafy.fintech.domain.episode.repository.StoryChoiceOptionRepository;
import com.ssafy.fintech.domain.game.entity.GameSession;
import com.ssafy.fintech.domain.game.entity.enums.Gender;
import com.ssafy.fintech.domain.game.repository.GameSessionRepository;
import com.ssafy.fintech.domain.game.repository.SessionQuizAnswerRepository;
import com.ssafy.fintech.domain.game.repository.SessionStoryAnswerRepository;
import com.ssafy.fintech.domain.quiz.repository.QuizChoiceRepository;
import com.ssafy.fintech.domain.quiz.repository.QuizQuestionRepository;
import com.ssafy.fintech.domain.report.dto.queue.ReportInputPayload;
import com.ssafy.fintech.domain.report.dto.response.ReportAcceptedResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportDetailResponse;
import com.ssafy.fintech.domain.report.entity.DiagnosisReport;
import com.ssafy.fintech.domain.report.entity.enums.EndingGrade;
import com.ssafy.fintech.domain.report.repository.DiagnosisReportRepository;
import com.ssafy.fintech.domain.report.repository.ReportRedisRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReportServiceImpl")
class ReportServiceImplTest {

	@Mock
	GameSessionRepository gameSessionRepository;
	@Mock
	SessionStoryAnswerRepository sessionStoryAnswerRepository;
	@Mock
	SessionQuizAnswerRepository sessionQuizAnswerRepository;
	@Mock
	EpisodeRepository episodeRepository;
	@Mock
	StoryChoiceOptionRepository storyChoiceOptionRepository;
	@Mock
	QuizChoiceRepository quizChoiceRepository;
	@Mock
	QuizQuestionRepository quizQuestionRepository;
	@Mock
	DiagnosisReportRepository diagnosisReportRepository;
	@Mock
	ReportRedisRepository reportRedisRepository;
	@Spy
	ObjectMapper objectMapper = new ObjectMapper();

	@InjectMocks
	ReportServiceImpl reportService;

	UUID memberId;
	UUID sessionId;
	UUID reportId;

	@BeforeEach
	void setUp() {
		memberId = UUID.randomUUID();
		sessionId = UUID.randomUUID();
		reportId = UUID.randomUUID();
	}

	/* ─────────── 검증 실패 케이스 ─────────── */

	@Nested
	@DisplayName("요청 검증 실패")
	class Validation {

		@Test
		@DisplayName("세션이 존재하지 않으면 SESSION_NOT_FOUND 예외가 발생한다")
		void sessionNotFound() {
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.empty());

			assertThatThrownBy(() -> reportService.requestReport(memberId, sessionId))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode").isEqualTo(SESSION_NOT_FOUND);
		}

		@Test
		@DisplayName("다른 멤버의 세션이면 SESSION_ACCESS_DENIED 예외가 발생한다")
		void sessionAccessDenied() {
			GameSession session = completedSession(UUID.randomUUID());
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));

			assertThatThrownBy(() -> reportService.requestReport(memberId, sessionId))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode").isEqualTo(SESSION_ACCESS_DENIED);
		}

		@Test
		@DisplayName("완료된 세션이 아니면 SESSION_NOT_COMPLETED 예외가 발생한다")
		void sessionNotCompleted() {
			GameSession session = inProgressSession(memberId);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));

			assertThatThrownBy(() -> reportService.requestReport(memberId, sessionId))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode").isEqualTo(SESSION_NOT_COMPLETED);
		}

		@Test
		@DisplayName("COMPLETED 상태의 보고서가 이미 존재하면 REPORT_ALREADY_EXISTS 예외가 발생한다")
		void reportAlreadyExists_whenCompleted() {
			GameSession session = completedSession(memberId);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(diagnosisReportRepository.findBySessionId(sessionId))
				.willReturn(Optional.of(reportWithCompletedStatus(sessionId)));

			assertThatThrownBy(() -> reportService.requestReport(memberId, sessionId))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode").isEqualTo(REPORT_ALREADY_EXISTS);
		}

		@Test
		@DisplayName("FAILED 상태의 보고서가 존재하면 REPORT_GENERATION_FAILED 예외가 발생한다")
		void reportGenerationFailed_whenStatusIsFailed() {
			GameSession session = completedSession(memberId);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(diagnosisReportRepository.findBySessionId(sessionId))
				.willReturn(Optional.of(reportWithFailedStatus(sessionId)));

			assertThatThrownBy(() -> reportService.requestReport(memberId, sessionId))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode").isEqualTo(REPORT_GENERATION_FAILED);
		}
	}

	/* ─────────── 멱등성 케이스 ─────────── */

	@Nested
	@DisplayName("멱등성")
	class Idempotency {

		@Test
		@DisplayName("PENDING 상태의 보고서가 이미 DB에 있으면 큐 push 없이 202를 반환한다 (처리 중)")
		void reportPending_inDb_returnImmediately() {
			GameSession session = completedSession(memberId);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(diagnosisReportRepository.findBySessionId(sessionId))
				.willReturn(Optional.of(reportWithoutFeedback(sessionId)));

			ReportAcceptedResponse response = reportService.requestReport(memberId, sessionId);

			assertThat(response.sessionId()).isEqualTo(sessionId.toString());
			then(reportRedisRepository).should(never()).pushToInputQueue(any());
			then(diagnosisReportRepository).should(never()).save(any());
		}

		@Test
		@DisplayName("DB에 없어도 Redis에 pending이 있으면 큐에 중복 전송 없이 202를 반환한다")
		void alreadyPending_inRedis_returnImmediately() {
			GameSession session = completedSession(memberId);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.empty());
			given(reportRedisRepository.isPending(sessionId)).willReturn(true);

			ReportAcceptedResponse response = reportService.requestReport(memberId, sessionId);

			assertThat(response.sessionId()).isEqualTo(sessionId.toString());
			then(reportRedisRepository).should(never()).pushToInputQueue(any());
			then(diagnosisReportRepository).should(never()).save(any());
		}
	}

	/* ─────────── 정상 처리 케이스 ─────────── */

	@Nested
	@DisplayName("정상 처리")
	class Success {

		@Test
		@DisplayName("정상 요청이면 DiagnosisReport를 DB에 저장하고 INPUT_QUEUE에 페이로드를 전송한다")
		void requestReport_savesReport_andPushesToQueue() {
			GameSession session = completedSession(memberId);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.empty());
			given(reportRedisRepository.isPending(sessionId)).willReturn(false);
			given(sessionStoryAnswerRepository.findAllBySessionId(sessionId)).willReturn(List.of());
			given(storyChoiceOptionRepository.findAllById(any())).willReturn(List.of());
			given(episodeRepository.findAllById(any())).willReturn(List.of());
			given(sessionQuizAnswerRepository.findAllBySessionId(sessionId)).willReturn(List.of());

			ReportAcceptedResponse response = reportService.requestReport(memberId, sessionId);

			assertThat(response.sessionId()).isEqualTo(sessionId.toString());
			then(diagnosisReportRepository).should().save(any(DiagnosisReport.class));
			then(reportRedisRepository).should().markPending(eq(sessionId), anyString());
			then(reportRedisRepository).should().pushToInputQueue(anyString());
		}

		@Test
		@DisplayName("DB 저장 시 feedback 컬럼은 null이고 집계값과 등급은 채워진다")
		void savedReport_hasCounts_andNullFeedback() {
			GameSession session = sessionWithBalance(memberId, 2_500_000);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.empty());
			given(reportRedisRepository.isPending(sessionId)).willReturn(false);
			given(sessionStoryAnswerRepository.findAllBySessionId(sessionId)).willReturn(List.of());
			given(storyChoiceOptionRepository.findAllById(any())).willReturn(List.of());
			given(episodeRepository.findAllById(any())).willReturn(List.of());
			given(sessionQuizAnswerRepository.findAllBySessionId(sessionId)).willReturn(List.of());

			reportService.requestReport(memberId, sessionId);

			ArgumentCaptor<DiagnosisReport> captor = ArgumentCaptor.forClass(DiagnosisReport.class);
			then(diagnosisReportRepository).should().save(captor.capture());
			DiagnosisReport saved = captor.getValue();

			assertThat(saved.getSessionId()).isEqualTo(sessionId);
			assertThat(saved.getEndingGrade()).isEqualTo(EndingGrade.A); // 2,500,000 → A
			assertThat(saved.getFinalBalance()).isEqualTo(2_500_000);
			assertThat(saved.getFinKnowFeedback()).isNull();
			assertThat(saved.getFinActFeedback()).isNull();
			assertThat(saved.getFinImpulseFeedback()).isNull();
			assertThat(saved.getFinCheatFeedback()).isNull();
			assertThat(saved.getFinAllFeedback()).isNull();
		}

		@Test
		@DisplayName("INPUT_QUEUE 페이로드에 sessionId, 집계값, 등급이 올바르게 담긴다")
		void inputPayload_containsCorrectData() throws Exception {
			GameSession session = completedSession(memberId); // balance=500,000
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.empty());
			given(reportRedisRepository.isPending(sessionId)).willReturn(false);
			given(sessionStoryAnswerRepository.findAllBySessionId(sessionId)).willReturn(List.of());
			given(storyChoiceOptionRepository.findAllById(any())).willReturn(List.of());
			given(episodeRepository.findAllById(any())).willReturn(List.of());
			given(sessionQuizAnswerRepository.findAllBySessionId(sessionId)).willReturn(List.of());

			reportService.requestReport(memberId, sessionId);

			ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
			then(reportRedisRepository).should().pushToInputQueue(captor.capture());
			ReportInputPayload payload = objectMapper.readValue(captor.getValue(), ReportInputPayload.class);

			assertThat(payload.sessionId()).isEqualTo(sessionId.toString());
			assertThat(payload.retryCount()).isEqualTo(0);
			assertThat(payload.finalBalance()).isEqualTo(500_000);
			assertThat(payload.storyChoices()).isEmpty();
			assertThat(payload.quizSummary().wrongQuestions()).isEmpty();
		}
	}

	/* ─────────── EndingGrade 계산 케이스 ─────────── */

	@Nested
	@DisplayName("EndingGrade 계산")
	class EndingGradeCalculation {

		@Test
		@DisplayName("잔액 3,000,000 이상이면 S등급이다 (노트북 구매 성공)")
		void grade_S_when_balance_3000000_or_more() throws Exception {
			assertGrade(3_000_000, "S");
			assertGrade(4_000_000, "S");
		}

		@Test
		@DisplayName("잔액 2,000,000 이상 3,000,000 미만이면 A등급이다")
		void grade_A_when_balance_2000000_to_2999999() throws Exception {
			assertGrade(2_000_000, "A");
			assertGrade(2_999_999, "A");
		}

		@Test
		@DisplayName("잔액 1,000,000 이상 2,000,000 미만이면 B등급이다")
		void grade_B_when_balance_1000000_to_1999999() throws Exception {
			assertGrade(1_000_000, "B");
			assertGrade(1_999_999, "B");
		}

		@Test
		@DisplayName("잔액 1,000,000 미만이면 F등급이다 (음수 포함)")
		void grade_F_when_balance_below_1000000() throws Exception {
			assertGrade(999_999, "F");
			assertGrade(0, "F");
			assertGrade(-500_000, "F");
		}

		private void assertGrade(int balance, String expectedGrade) throws Exception {
			given(gameSessionRepository.findById(sessionId))
				.willReturn(Optional.of(sessionWithBalance(memberId, balance)));
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.empty());
			given(reportRedisRepository.isPending(sessionId)).willReturn(false);
			given(sessionStoryAnswerRepository.findAllBySessionId(sessionId)).willReturn(List.of());
			given(storyChoiceOptionRepository.findAllById(any())).willReturn(List.of());
			given(episodeRepository.findAllById(any())).willReturn(List.of());
			given(sessionQuizAnswerRepository.findAllBySessionId(sessionId)).willReturn(List.of());

			reportService.requestReport(memberId, sessionId);

			ArgumentCaptor<DiagnosisReport> reportCaptor = ArgumentCaptor.forClass(DiagnosisReport.class);
			then(diagnosisReportRepository).should(atLeastOnce()).save(reportCaptor.capture());
			DiagnosisReport saved = reportCaptor.getValue();
			assertThat(saved.getEndingGrade().name()).isEqualTo(expectedGrade);
		}
	}

	/* ─────────── ReportCategory 집계 케이스 ─────────── */

	@Nested
	@DisplayName("ReportCategory 집계 계산")
	class AggregationCount {

		@Test
		@DisplayName("스토리 선택 기록이 있으면 카테고리별 카운트가 집계된다")
		void counts_aggregated_from_story_answers() throws Exception {
			UUID choice1Id = UUID.randomUUID();
			UUID choice2Id = UUID.randomUUID();
			UUID choice3Id = UUID.randomUUID();
			UUID episodeId = UUID.randomUUID();

			GameSession session = completedSession(memberId);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.empty());
			given(reportRedisRepository.isPending(sessionId)).willReturn(false);
			given(sessionStoryAnswerRepository.findAllBySessionId(sessionId)).willReturn(List.of(
				storyAnswer(sessionId, episodeId, choice1Id),
				storyAnswer(sessionId, episodeId, choice2Id),
				storyAnswer(sessionId, episodeId, choice3Id)));
			given(storyChoiceOptionRepository.findAllById(any())).willReturn(List.of(
				storyChoice(choice1Id, episodeId, ReportCategory.IMPULSE),
				storyChoice(choice2Id, episodeId, ReportCategory.FRAUD),
				storyChoice(choice3Id, episodeId, ReportCategory.FINANCIAL)));
			given(episodeRepository.findAllById(any())).willReturn(List.of(episode(episodeId)));
			given(sessionQuizAnswerRepository.findAllBySessionId(sessionId)).willReturn(List.of());

			reportService.requestReport(memberId, sessionId);

			ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
			then(reportRedisRepository).should().pushToInputQueue(captor.capture());
			ReportInputPayload payload = objectMapper.readValue(captor.getValue(), ReportInputPayload.class);

			assertThat(payload.storyChoices().stream().filter(c -> "IMPULSE".equals(c.reportCategory())).count())
				.isEqualTo(1);
			assertThat(payload.storyChoices().stream().filter(c -> "FRAUD".equals(c.reportCategory())).count())
				.isEqualTo(1);
			assertThat(payload.storyChoices().stream().filter(c -> "FINANCIAL".equals(c.reportCategory())).count())
				.isEqualTo(1);
			assertThat(payload.storyChoices()).hasSize(3);
		}

		@Test
		@DisplayName("집계된 카운트가 DB 저장 시에도 동일하게 반영된다")
		void counts_reflected_in_saved_report() {
			UUID choice1Id = UUID.randomUUID();
			UUID choice2Id = UUID.randomUUID();
			UUID episodeId = UUID.randomUUID();

			GameSession session = completedSession(memberId);
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.empty());
			given(reportRedisRepository.isPending(sessionId)).willReturn(false);
			given(sessionStoryAnswerRepository.findAllBySessionId(sessionId)).willReturn(List.of(
				storyAnswer(sessionId, episodeId, choice1Id),
				storyAnswer(sessionId, episodeId, choice2Id)));
			given(storyChoiceOptionRepository.findAllById(any())).willReturn(List.of(
				storyChoice(choice1Id, episodeId, ReportCategory.IMPULSE),
				storyChoice(choice2Id, episodeId, ReportCategory.FRAUD)));
			given(episodeRepository.findAllById(any())).willReturn(List.of(episode(episodeId)));
			given(sessionQuizAnswerRepository.findAllBySessionId(sessionId)).willReturn(List.of());

			reportService.requestReport(memberId, sessionId);

			ArgumentCaptor<DiagnosisReport> captor = ArgumentCaptor.forClass(DiagnosisReport.class);
			then(diagnosisReportRepository).should().save(captor.capture());
			DiagnosisReport saved = captor.getValue();

			assertThat(saved.getImpulseCount()).isEqualTo(1);
			assertThat(saved.getFraudCount()).isEqualTo(1);
			assertThat(saved.getFinancialBehaviorCount()).isEqualTo(0);
		}
	}

	@Nested
	@DisplayName("보고서 상세 조회")
	class GetReport {

		@Test
		@DisplayName("reportId로 보고서를 조회하고 소유 세션이면 상세 응답을 반환한다")
		void getReport_byReportId() {
			DiagnosisReport report = reportWithCompletedStatus(sessionId, reportId);
			GameSession session = completedSession(memberId);
			given(diagnosisReportRepository.findById(reportId)).willReturn(Optional.of(report));
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(session));

			Optional<ReportDetailResponse> result = reportService.getReport(memberId, reportId);

			assertThat(result).isPresent();
			assertThat(result.get().reportId()).isEqualTo(reportId);
			assertThat(result.get().sessionId()).isEqualTo(sessionId);
		}

		@Test
		@DisplayName("reportId에 해당하는 보고서가 없으면 REPORT_NOT_FOUND 예외가 발생한다")
		void getReport_reportNotFound() {
			given(diagnosisReportRepository.findById(reportId)).willReturn(Optional.empty());

			assertThatThrownBy(() -> reportService.getReport(memberId, reportId))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode").isEqualTo(REPORT_NOT_FOUND);
		}

		@Test
		@DisplayName("보고서가 참조하는 세션이 없으면 SESSION_NOT_FOUND 예외가 발생한다")
		void getReport_sessionNotFound() {
			DiagnosisReport report = reportWithCompletedStatus(sessionId, reportId);
			given(diagnosisReportRepository.findById(reportId)).willReturn(Optional.of(report));
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.empty());

			assertThatThrownBy(() -> reportService.getReport(memberId, reportId))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode").isEqualTo(SESSION_NOT_FOUND);
		}

		@Test
		@DisplayName("본인 세션이 아니면 SESSION_ACCESS_DENIED 예외가 발생한다")
		void getReport_sessionAccessDenied() {
			DiagnosisReport report = reportWithCompletedStatus(sessionId, reportId);
			given(diagnosisReportRepository.findById(reportId)).willReturn(Optional.of(report));
			given(gameSessionRepository.findById(sessionId))
				.willReturn(Optional.of(completedSession(UUID.randomUUID())));

			assertThatThrownBy(() -> reportService.getReport(memberId, reportId))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode").isEqualTo(SESSION_ACCESS_DENIED);
		}

		@Test
		@DisplayName("피드백이 아직 없으면 Optional.empty를 반환한다")
		void getReport_returnsEmptyWhenPending() {
			DiagnosisReport report = reportWithoutFeedback(sessionId, reportId);
			given(diagnosisReportRepository.findById(reportId)).willReturn(Optional.of(report));
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(completedSession(memberId)));

			Optional<ReportDetailResponse> result = reportService.getReport(memberId, reportId);

			assertThat(result).isEmpty();
		}

		@Test
		@DisplayName("FAILED 상태면 REPORT_GENERATION_FAILED 예외가 발생한다")
		void getReport_generationFailed() {
			DiagnosisReport report = reportWithFailedStatus(sessionId, reportId);
			given(diagnosisReportRepository.findById(reportId)).willReturn(Optional.of(report));
			given(gameSessionRepository.findById(sessionId)).willReturn(Optional.of(completedSession(memberId)));

			assertThatThrownBy(() -> reportService.getReport(memberId, reportId))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode").isEqualTo(REPORT_GENERATION_FAILED);
		}
	}

	/* ─────────── 픽스처 헬퍼 ─────────── */

	private GameSession inProgressSession(UUID memberId) {
		return GameSession.builder()
			.memberId(memberId)
			.nickname("테스터")
			.gender(Gender.MAN)
			.build();
	}

	private GameSession completedSession(UUID memberId) {
		GameSession session = inProgressSession(memberId);
		session.complete();
		return session;
	}

	private GameSession sessionWithBalance(UUID memberId, int balance) {
		GameSession session = completedSession(memberId);
		session.applyBalanceDelta(balance - 500_000);
		return session;
	}

	private com.ssafy.fintech.domain.game.entity.SessionStoryAnswer storyAnswer(
		UUID sessionId, UUID episodeId, UUID choiceId) {
		return com.ssafy.fintech.domain.game.entity.SessionStoryAnswer.builder()
			.sessionId(sessionId)
			.episodeId(episodeId)
			.choiceId(choiceId)
			.build();
	}

	private StoryChoiceOption storyChoice(UUID id, UUID episodeId, ReportCategory category) {
		StoryChoiceOption option = StoryChoiceOption.builder()
			.episodeId(episodeId)
			.optionLabel(ChoiceLabel.A)
			.displayCost("30만원")
			.description("테스트 선택지")
			.balanceDelta(-300_000)
			.reportCategory(category)
			.build();
		try {
			java.lang.reflect.Field field = StoryChoiceOption.class.getDeclaredField("id");
			field.setAccessible(true);
			field.set(option, id);
		} catch (Exception ignored) {}
		return option;
	}

	private Episode episode(UUID id) {
		Episode ep = Episode.builder()
			.episodeKey("ep-key-test")
			.month(1)
			.week(1)
			.title("테스트 에피소드")
			.episodeType(EpisodeType.STORY)
			.build();
		try {
			java.lang.reflect.Field field = Episode.class.getDeclaredField("id");
			field.setAccessible(true);
			field.set(ep, id);
		} catch (Exception ignored) {}
		return ep;
	}

	private DiagnosisReport reportWithoutFeedback(UUID sessionId) {
		return reportWithoutFeedback(sessionId, UUID.randomUUID());
	}

	private DiagnosisReport reportWithoutFeedback(UUID sessionId, UUID reportId) {
		DiagnosisReport report = DiagnosisReport.builder()
			.sessionId(sessionId)
			.endingGrade(EndingGrade.F)
			.finalBalance(500_000)
			.impulseCount(0)
			.fraudCount(0)
			.financialBehaviorCount(0)
			.build();
		assignReportId(report, reportId);
		return report;
	}

	private DiagnosisReport reportWithCompletedStatus(UUID sessionId) {
		return reportWithCompletedStatus(sessionId, UUID.randomUUID());
	}

	private DiagnosisReport reportWithCompletedStatus(UUID sessionId, UUID reportId) {
		DiagnosisReport report = DiagnosisReport.builder()
			.sessionId(sessionId)
			.endingGrade(EndingGrade.A)
			.finalBalance(2_500_000)
			.impulseCount(1)
			.fraudCount(0)
			.financialBehaviorCount(5)
			.build();
		assignReportId(report, reportId);
		report.changeFeedback("금융지식 피드백", "금융행동 피드백", "충동구매 피드백", "사기 피드백", "종합 피드백");
		return report;
	}

	private DiagnosisReport reportWithFailedStatus(UUID sessionId) {
		return reportWithFailedStatus(sessionId, UUID.randomUUID());
	}

	private DiagnosisReport reportWithFailedStatus(UUID sessionId, UUID reportId) {
		DiagnosisReport report = DiagnosisReport.builder()
			.sessionId(sessionId)
			.endingGrade(EndingGrade.F)
			.finalBalance(500_000)
			.impulseCount(0)
			.fraudCount(0)
			.financialBehaviorCount(0)
			.build();
		assignReportId(report, reportId);
		report.markFailed();
		return report;
	}

	private void assignReportId(DiagnosisReport report, UUID reportId) {
		try {
			java.lang.reflect.Field field = DiagnosisReport.class.getDeclaredField("id");
			field.setAccessible(true);
			field.set(report, reportId);
		} catch (Exception ignored) {}
	}
}
