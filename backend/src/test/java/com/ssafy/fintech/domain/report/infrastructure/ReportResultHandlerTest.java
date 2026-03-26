package com.ssafy.fintech.domain.report.infrastructure;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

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
import com.ssafy.fintech.domain.report.dto.queue.ReportInputPayload;
import com.ssafy.fintech.domain.report.entity.DiagnosisReport;
import com.ssafy.fintech.domain.report.entity.enums.EndingGrade;
import com.ssafy.fintech.domain.report.entity.enums.ReportStatus;
import com.ssafy.fintech.domain.report.repository.DiagnosisReportRepository;
import com.ssafy.fintech.domain.report.repository.ReportRedisRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReportResultHandler - SUCCESS/FAILED 큐 처리")
class ReportResultHandlerTest {

	@Mock
	ReportRedisRepository reportRedisRepository;
	@Mock
	DiagnosisReportRepository diagnosisReportRepository;
	@Spy
	ObjectMapper objectMapper = new ObjectMapper();

	@InjectMocks
	ReportResultHandler handler;

	UUID sessionId;
	String sessionIdStr;

	@BeforeEach
	void setUp() {
		sessionId = UUID.randomUUID();
		sessionIdStr = sessionId.toString();
	}

	/* ─────────── SUCCESS_QUEUE 처리 ─────────── */

	@Nested
	@DisplayName("SUCCESS_QUEUE 처리")
	class HandleSuccess {

		@Test
		@DisplayName("AI 피드백이 오면 기존 DiagnosisReport에 feedback을 업데이트하고 pending을 제거한다")
		void updates_feedback_on_existing_report() throws Exception {
			DiagnosisReport report = reportWithoutFeedback(sessionId);
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.of(report));

			handler.handleSuccess(successPayload(sessionIdStr));

			assertThat(report.getFinKnowFeedback()).isEqualTo("금융지식 피드백");
			assertThat(report.getFinActFeedback()).isEqualTo("금융행동 피드백");
			assertThat(report.getFinImpulseFeedback()).isEqualTo("충동구매 피드백");
			assertThat(report.getFinCheatFeedback()).isEqualTo("보이스피싱 피드백");
			assertThat(report.getFinAllFeedback()).isEqualTo("종합 피드백");
			then(reportRedisRepository).should().removePending(sessionId);
		}

		@Test
		@DisplayName("feedback 업데이트 시 새 레코드를 save()하지 않는다 (더티 체킹 방식)")
		void does_not_call_save_on_update() throws Exception {
			DiagnosisReport report = reportWithoutFeedback(sessionId);
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.of(report));

			handler.handleSuccess(successPayload(sessionIdStr));

			then(diagnosisReportRepository).should(never()).save(any());
		}

		@Test
		@DisplayName("DB에 보고서 레코드가 없으면 pending만 제거하고 종료한다")
		void no_db_record_removes_pending_only() throws Exception {
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.empty());

			handler.handleSuccess(successPayload(sessionIdStr));

			then(diagnosisReportRepository).should(never()).save(any());
			then(reportRedisRepository).should().removePending(sessionId);
		}

		@Test
		@DisplayName("이미 COMPLETED 상태이면 중복 업데이트 없이 pending만 제거한다 (멱등성)")
		void already_completed_skips_update() throws Exception {
			DiagnosisReport report = reportWithCompletedStatus(sessionId);
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.of(report));

			String originalFeedback = report.getFinAllFeedback();
			handler.handleSuccess(successPayload(sessionIdStr));

			assertThat(report.getFinAllFeedback()).isEqualTo(originalFeedback);
			assertThat(report.getStatus()).isEqualTo(ReportStatus.COMPLETED);
			then(reportRedisRepository).should().removePending(sessionId);
		}

		@Test
		@DisplayName("FAILED 상태 보고서에 SUCCESS 메시지가 오면 feedback을 덮어쓰지 않고 pending만 제거한다")
		void failed_report_ignores_success_message() throws Exception {
			DiagnosisReport report = reportWithFailedStatus(sessionId);
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.of(report));

			handler.handleSuccess(successPayload(sessionIdStr));

			assertThat(report.getStatus()).isEqualTo(ReportStatus.FAILED);
			assertThat(report.getFinAllFeedback()).isNull();
			then(reportRedisRepository).should().removePending(sessionId);
		}
	}

	/* ─────────── FAILED_QUEUE 처리 ─────────── */

	@Nested
	@DisplayName("FAILED_QUEUE 처리")
	class HandleFailed {

		@Test
		@DisplayName("retryCount < 3이면 retryCount를 증가시켜 INPUT_QUEUE에 재시도 요청을 전송한다")
		void retries_when_retryCount_below_max() throws Exception {
			given(reportRedisRepository.getPendingPayload(sessionId))
				.willReturn(inputPayloadJson(sessionIdStr, 1, 400_000, "B"));
			given(reportRedisRepository.getPendingRetryCount(sessionId)).willReturn(1);

			handler.handleFailed(failedPayload(sessionIdStr, 1));

			ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
			then(reportRedisRepository).should().pushToInputQueue(captor.capture());
			ReportInputPayload retried = objectMapper.readValue(captor.getValue(), ReportInputPayload.class);

			assertThat(retried.retryCount()).isEqualTo(2);
			assertThat(retried.sessionId()).isEqualTo(sessionIdStr);
			then(reportRedisRepository).should().updatePendingPayload(eq(sessionId), anyString(), eq(2));
			then(reportRedisRepository).should(never()).removePending(any());
		}

		@Test
		@DisplayName("retryCount가 0이면 retryCount=1로 재시도 요청을 전송한다")
		void retries_from_zero_retry_count() throws Exception {
			given(reportRedisRepository.getPendingPayload(sessionId))
				.willReturn(inputPayloadJson(sessionIdStr, 0, 3_000_000, "S"));

			handler.handleFailed(failedPayload(sessionIdStr, 0));

			ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
			then(reportRedisRepository).should().pushToInputQueue(captor.capture());
			ReportInputPayload retried = objectMapper.readValue(captor.getValue(), ReportInputPayload.class);
			assertThat(retried.retryCount()).isEqualTo(1);
		}

		@Test
		@DisplayName("retryCount >= 3이면 DiagnosisReport를 FAILED로 마킹하고 pending을 제거한다")
		void gives_up_when_max_retry_exceeded() throws Exception {
			DiagnosisReport report = reportWithoutFeedback(sessionId);
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.of(report));
			given(reportRedisRepository.getPendingRetryCount(sessionId)).willReturn(3);

			handler.handleFailed(failedPayload(sessionIdStr, 3));

			assertThat(report.getStatus()).isEqualTo(ReportStatus.FAILED_AI_ERROR);
			then(reportRedisRepository).should(never()).pushToInputQueue(any());
			then(reportRedisRepository).should().removePending(sessionId);
		}

		@Test
		@DisplayName("pending 페이로드가 없으면 재시도하지 않는다")
		void no_pending_payload_skips_retry() throws Exception {
			given(reportRedisRepository.getPendingPayload(sessionId)).willReturn(null);

			handler.handleFailed(failedPayload(sessionIdStr, 0));

			then(reportRedisRepository).should(never()).pushToInputQueue(any());
		}
	}

	/* ─────────── 타임아웃 FAILED 전이 ─────────── */

	@Nested
	@DisplayName("타임아웃 FAILED 전이")
	class MarkFailedBySessionId {

		@Test
		@DisplayName("DB에 보고서가 있으면 FAILED 상태로 전이한다")
		void marks_report_as_failed_when_exists() {
			DiagnosisReport report = reportWithoutFeedback(sessionId);
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.of(report));

			handler.markFailedBySessionId(sessionId);

			assertThat(report.getStatus()).isEqualTo(ReportStatus.FAILED_AI_ERROR);
		}

		@Test
		@DisplayName("DB에 보고서가 없으면 예외 없이 종료한다")
		void does_nothing_when_report_not_found() {
			given(diagnosisReportRepository.findBySessionId(sessionId)).willReturn(Optional.empty());

			assertThatNoException().isThrownBy(() -> handler.markFailedBySessionId(sessionId));
		}
	}

	/* ─────────── 픽스처 헬퍼 ─────────── */

	private String successPayload(String sessionId) {
		return """
			{
			  "sessionId": "%s",
			  "feedback": {
			    "FinKnow": "금융지식 피드백",
			    "FinAct": "금융행동 피드백",
			    "FinImpulse": "충동구매 피드백",
			    "FinCheat": "보이스피싱 피드백",
			    "FinAll": "종합 피드백"
			  }
			}""".formatted(sessionId);
	}

	private String failedPayload(String sessionId, int retryCount) {
		return """
			{"sessionId": "%s", "errorType": "AI_ERROR", "errors": []}
			""".formatted(sessionId);
	}

	private String inputPayloadJson(String sessionId, int retryCount, int balance, String grade) {
		return """
			{
			  "sessionId": "%s",
			  "retryCount": %d,
			  "finalBalance": %d,
			  "storyChoices": [],
			  "quizSummary": {"totalCount": 0, "correctCount": 0, "wrongQuestions": []}
			}""".formatted(sessionId, retryCount, balance);
	}

	private DiagnosisReport reportWithoutFeedback(UUID sessionId) {
		return DiagnosisReport.builder()
			.sessionId(sessionId)
			.endingGrade(EndingGrade.A)
			.finalBalance(2_500_000)
			.impulseCount(2)
			.fraudCount(0)
			.financialBehaviorCount(10)
			.build();
	}

	private DiagnosisReport reportWithCompletedStatus(UUID sessionId) {
		DiagnosisReport report = DiagnosisReport.builder()
			.sessionId(sessionId)
			.endingGrade(EndingGrade.A)
			.finalBalance(2_500_000)
			.impulseCount(2)
			.fraudCount(0)
			.financialBehaviorCount(10)
			.build();
		report.changeFeedback("기존 금융지식 피드백", "기존 금융행동 피드백", "기존 충동구매 피드백", "기존 사기 피드백", "기존 종합 피드백");
		return report;
	}

	private DiagnosisReport reportWithFailedStatus(UUID sessionId) {
		DiagnosisReport report = DiagnosisReport.builder()
			.sessionId(sessionId)
			.endingGrade(EndingGrade.A)
			.finalBalance(2_500_000)
			.impulseCount(2)
			.fraudCount(0)
			.financialBehaviorCount(10)
			.build();
		report.markFailed();
		return report;
	}
}
