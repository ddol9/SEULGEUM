package com.ssafy.fintech.domain.report.controller;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithSecurityContext;
import org.springframework.security.test.context.support.WithSecurityContextFactory;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.auth.repository.AuthRedisRepository;
import com.ssafy.fintech.domain.report.dto.response.ReportAcceptedResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportDetailResponse;
import com.ssafy.fintech.domain.report.dto.response.ReportFeedbackResponse;
import com.ssafy.fintech.domain.report.entity.enums.EndingGrade;
import com.ssafy.fintech.domain.report.repository.ReportRedisRepository;
import com.ssafy.fintech.domain.report.service.ReportService;

@SpringBootTest(properties = "spring.profiles.active=test")
@AutoConfigureMockMvc
@DisplayName("ReportController")
class ReportControllerTest {

	/* ─────────── @WithMockMember ─────────── */

	@Target(ElementType.METHOD)
	@Retention(RetentionPolicy.RUNTIME)
	@WithSecurityContext(factory = WithMockMemberFactory.class)
	@interface WithMockMember{

		String id() default "00000000-0000-0000-0000-000000000001";
	}

	static class WithMockMemberFactory implements WithSecurityContextFactory<WithMockMember> {

		@Override
		public SecurityContext createSecurityContext(WithMockMember annotation) {
			SecurityContext ctx = SecurityContextHolder.createEmptyContext();
			UUID memberId = UUID.fromString(annotation.id());
			ctx.setAuthentication(new UsernamePasswordAuthenticationToken(
				memberId, null, List.of(new SimpleGrantedAuthority("ROLE_USER"))));
			return ctx;
		}
	}

	/* ─────────── Setup ─────────── */

	@Autowired
	MockMvc mockMvc;

	@MockitoBean
	RedisConnectionFactory redisConnectionFactory;
	@MockitoBean
	AuthRedisRepository authRedisRepository;
	@MockitoBean
	ReportRedisRepository reportRedisRepository;
	@MockitoBean
	ReportService reportService;

	UUID sessionId;
	UUID reportId;

	@BeforeEach
	void setUp() {
		sessionId = UUID.randomUUID();
		reportId = UUID.randomUUID();
	}

	/* ─────────── 정상 케이스 ─────────── */

	@Nested
	@DisplayName("정상 케이스")
	class Success {

		@Test
		@WithMockMember
		@DisplayName("정상 요청 시 202와 sessionId를 반환한다")
		void requestReport_returns202() throws Exception {
			given(reportService.requestReport(any(), eq(sessionId)))
				.willReturn(ReportAcceptedResponse.of(sessionId));

			mockMvc.perform(post("/sessions/{sessionId}/reports", sessionId))
				.andExpect(status().isAccepted())
				.andExpect(jsonPath("$.status").value(202))
				.andExpect(jsonPath("$.data.sessionId").value(sessionId.toString()));
		}
	}

	@Nested
	@DisplayName("보고서 상세 조회")
	class GetReport {

		@Test
		@WithMockMember
		@DisplayName("생성 완료된 보고서가 있으면 200과 reportId를 반환한다")
		void getReport_returns200() throws Exception {
			ReportDetailResponse response = new ReportDetailResponse(
				reportId,
				sessionId,
				EndingGrade.A,
				320_000,
				2,
				0,
				7,
				new ReportFeedbackResponse("지식", "행동", "충동", "사기", "종합"),
				null);
			given(reportService.getReport(any(), eq(reportId)))
				.willReturn(java.util.Optional.of(response));

			mockMvc.perform(get("/reports/{reportId}", reportId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value(200))
				.andExpect(jsonPath("$.data.reportId").value(reportId.toString()))
				.andExpect(jsonPath("$.data.sessionId").value(sessionId.toString()));
		}

		@Test
		@WithMockMember
		@DisplayName("보고서 생성 중이면 202를 반환한다")
		void getReport_returns202WhenPending() throws Exception {
			given(reportService.getReport(any(), eq(reportId)))
				.willReturn(java.util.Optional.empty());

			mockMvc.perform(get("/reports/{reportId}", reportId))
				.andExpect(status().isAccepted())
				.andExpect(jsonPath("$.status").value(202))
				.andExpect(jsonPath("$.message").value("보고서 생성 중입니다."));
		}

		@Test
		@WithMockMember
		@DisplayName("REPORT_NOT_FOUND → 404")
		void getReportNotFound_returns404() throws Exception {
			given(reportService.getReport(any(), any()))
				.willThrow(new BusinessException(REPORT_NOT_FOUND));

			mockMvc.perform(get("/reports/{reportId}", reportId))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("REPORT_NOT_FOUND"));
		}

		@Test
		@WithMockMember
		@DisplayName("SESSION_ACCESS_DENIED → 403")
		void getReportAccessDenied_returns403() throws Exception {
			given(reportService.getReport(any(), any()))
				.willThrow(new BusinessException(SESSION_ACCESS_DENIED));

			mockMvc.perform(get("/reports/{reportId}", reportId))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("SESSION_ACCESS_DENIED"));
		}
	}

	/* ─────────── 인증 실패 ─────────── */

	@Nested
	@DisplayName("인증 실패")
	class Auth {

		@Test
		@DisplayName("인증 없이 요청하면 401을 반환한다")
		void unauthenticated_returns401() throws Exception {
			mockMvc.perform(post("/sessions/{sessionId}/reports", sessionId))
				.andExpect(status().isUnauthorized());
		}
	}

	/* ─────────── 비즈니스 예외 → HTTP 상태 매핑 ─────────── */

	@Nested
	@DisplayName("비즈니스 예외 → HTTP 상태 매핑")
	class ErrorMapping {

		@Test
		@WithMockMember
		@DisplayName("SESSION_NOT_FOUND → 404")
		void sessionNotFound_returns404() throws Exception {
			given(reportService.requestReport(any(), any()))
				.willThrow(new BusinessException(SESSION_NOT_FOUND));

			mockMvc.perform(post("/sessions/{sessionId}/reports", sessionId))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("SESSION_NOT_FOUND"));
		}

		@Test
		@WithMockMember
		@DisplayName("SESSION_ACCESS_DENIED → 403")
		void sessionAccessDenied_returns403() throws Exception {
			given(reportService.requestReport(any(), any()))
				.willThrow(new BusinessException(SESSION_ACCESS_DENIED));

			mockMvc.perform(post("/sessions/{sessionId}/reports", sessionId))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("SESSION_ACCESS_DENIED"));
		}

		@Test
		@WithMockMember
		@DisplayName("SESSION_NOT_COMPLETED → 409")
		void sessionNotCompleted_returns409() throws Exception {
			given(reportService.requestReport(any(), any()))
				.willThrow(new BusinessException(SESSION_NOT_COMPLETED));

			mockMvc.perform(post("/sessions/{sessionId}/reports", sessionId))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("SESSION_NOT_COMPLETED"));
		}

		@Test
		@WithMockMember
		@DisplayName("REPORT_ALREADY_EXISTS → 409")
		void reportAlreadyExists_returns409() throws Exception {
			given(reportService.requestReport(any(), any()))
				.willThrow(new BusinessException(REPORT_ALREADY_EXISTS));

			mockMvc.perform(post("/sessions/{sessionId}/reports", sessionId))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("REPORT_ALREADY_EXISTS"));
		}
	}
}
