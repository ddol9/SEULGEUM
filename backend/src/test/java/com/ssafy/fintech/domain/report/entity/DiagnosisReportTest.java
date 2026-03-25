package com.ssafy.fintech.domain.report.entity;

import static org.assertj.core.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.ssafy.fintech.domain.report.entity.enums.EndingGrade;
import com.ssafy.fintech.domain.report.entity.enums.ReportStatus;

class DiagnosisReportTest {

	@Test
	void 피드백_5종을_정상적으로_저장한다() {
		// given
		UUID sessionId = UUID.randomUUID();

		// when
		DiagnosisReport report = DiagnosisReport.builder()
			.sessionId(sessionId)
			.endingGrade(EndingGrade.A)
			.finalBalance(320000)
			.impulseCount(2)
			.fraudCount(0)
			.financialBehaviorCount(4)
			.finKnowFeedback("퀴즈 10문제 중 7문제를 맞혔습니다.")
			.finActFeedback("고정지출을 꼬박꼬박 납부하는 안정적인 금융 습관을 보여줬습니다.")
			.finImpulseFeedback("충동구매 상황에서 2회 즉각 소비를 선택했습니다.")
			.finCheatFeedback("스미싱 문자 상황에서 올바르게 대응했습니다.")
			.finAllFeedback("전반적으로 안정적인 금융 생활을 영위하고 있습니다.")
			.build();

		// then
		assertThat(report.getSessionId()).isEqualTo(sessionId);
		assertThat(report.getEndingGrade()).isEqualTo(EndingGrade.A);
		assertThat(report.getFinalBalance()).isEqualTo(320000);
		assertThat(report.getImpulseCount()).isEqualTo(2);
		assertThat(report.getFraudCount()).isEqualTo(0);
		assertThat(report.getFinancialBehaviorCount()).isEqualTo(4);
		assertThat(report.getFinKnowFeedback()).isEqualTo("퀴즈 10문제 중 7문제를 맞혔습니다.");
		assertThat(report.getFinActFeedback()).isEqualTo("고정지출을 꼬박꼬박 납부하는 안정적인 금융 습관을 보여줬습니다.");
		assertThat(report.getFinImpulseFeedback()).isEqualTo("충동구매 상황에서 2회 즉각 소비를 선택했습니다.");
		assertThat(report.getFinCheatFeedback()).isEqualTo("스미싱 문자 상황에서 올바르게 대응했습니다.");
		assertThat(report.getFinAllFeedback()).isEqualTo("전반적으로 안정적인 금융 생활을 영위하고 있습니다.");
	}

	@Test
	void 피드백_수정시_공백문자열은_null로_정규화된다() {
		// given
		DiagnosisReport report = DiagnosisReport.builder()
			.sessionId(UUID.randomUUID())
			.endingGrade(EndingGrade.B)
			.finalBalance(320000)
			.impulseCount(1)
			.fraudCount(0)
			.financialBehaviorCount(3)
			.finKnowFeedback("기존 지식 피드백")
			.finActFeedback("기존 행동 피드백")
			.finImpulseFeedback("기존 충동 피드백")
			.finCheatFeedback("기존 사기 피드백")
			.finAllFeedback("기존 종합 피드백")
			.build();

		// when
		report.changeFeedback(" ", "\t", null, "  올바르게 대응했습니다.  ", " ");

		// then
		assertThat(report.getFinKnowFeedback()).isNull();
		assertThat(report.getFinActFeedback()).isNull();
		assertThat(report.getFinImpulseFeedback()).isNull();
		assertThat(report.getFinCheatFeedback()).isEqualTo("올바르게 대응했습니다.");
		assertThat(report.getFinAllFeedback()).isNull();
	}

	@Test
	void 최초_생성_시_status는_PENDING이다() {
		// when
		DiagnosisReport report = DiagnosisReport.builder()
			.sessionId(UUID.randomUUID())
			.endingGrade(EndingGrade.A)
			.finalBalance(320000)
			.impulseCount(0)
			.fraudCount(0)
			.financialBehaviorCount(0)
			.build();

		// then
		assertThat(report.getStatus()).isEqualTo(ReportStatus.PENDING);
	}

	@Test
	void changeFeedback_호출_시_status가_COMPLETED로_변경된다() {
		// given
		DiagnosisReport report = DiagnosisReport.builder()
			.sessionId(UUID.randomUUID())
			.endingGrade(EndingGrade.A)
			.finalBalance(320000)
			.impulseCount(0)
			.fraudCount(0)
			.financialBehaviorCount(0)
			.build();

		// when
		report.changeFeedback("지식", "행동", "충동", "사기", "종합");

		// then
		assertThat(report.getStatus()).isEqualTo(ReportStatus.COMPLETED);
	}

	@Test
	void markFailed_호출_시_status가_FAILED로_변경된다() {
		// given
		DiagnosisReport report = DiagnosisReport.builder()
			.sessionId(UUID.randomUUID())
			.endingGrade(EndingGrade.F)
			.finalBalance(100000)
			.impulseCount(0)
			.fraudCount(0)
			.financialBehaviorCount(0)
			.build();

		// when
		report.markFailed();

		// then
		assertThat(report.getStatus()).isEqualTo(ReportStatus.FAILED);
	}

	@Test
	void COMPLETED_상태에서_markFailed_호출_시_상태가_변경되지_않는다() {
		// given
		DiagnosisReport report = DiagnosisReport.builder()
			.sessionId(UUID.randomUUID())
			.endingGrade(EndingGrade.A)
			.finalBalance(320000)
			.impulseCount(0)
			.fraudCount(0)
			.financialBehaviorCount(0)
			.build();
		report.changeFeedback("지식", "행동", "충동", "사기", "종합");

		// when
		report.markFailed();

		// then
		assertThat(report.getStatus()).isEqualTo(ReportStatus.COMPLETED);
	}

	@Test
	void 카운트가_음수면_예외가_발생한다() {
		// when // then
		assertThatThrownBy(() -> DiagnosisReport.builder()
			.sessionId(UUID.randomUUID())
			.endingGrade(EndingGrade.S)
			.finalBalance(500000)
			.impulseCount(-1)
			.fraudCount(0)
			.financialBehaviorCount(0)
			.build())
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("impulseCount must not be negative");
	}
}
