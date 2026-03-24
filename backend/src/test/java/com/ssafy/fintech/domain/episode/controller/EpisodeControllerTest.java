package com.ssafy.fintech.domain.episode.controller;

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
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithSecurityContext;
import org.springframework.security.test.context.support.WithSecurityContextFactory;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.auth.repository.AuthRedisRepository;
import com.ssafy.fintech.domain.episode.dto.request.StoryChoiceRequest;
import com.ssafy.fintech.domain.episode.dto.response.ChoiceResultResponse;
import com.ssafy.fintech.domain.episode.dto.response.DialogueDto;
import com.ssafy.fintech.domain.episode.dto.response.EpisodeResponse;
import com.ssafy.fintech.domain.episode.dto.response.PrologueEpisodeResult;
import com.ssafy.fintech.domain.episode.dto.response.QuizChoiceDto;
import com.ssafy.fintech.domain.episode.dto.response.QuizEpisodeResult;
import com.ssafy.fintech.domain.episode.dto.response.QuizQuestionDto;
import com.ssafy.fintech.domain.episode.dto.response.SceneDto;
import com.ssafy.fintech.domain.episode.dto.response.SeminarEpisodeResult;
import com.ssafy.fintech.domain.episode.dto.response.StoryChoiceDto;
import com.ssafy.fintech.domain.episode.dto.response.StoryEpisodeResult;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;
import com.ssafy.fintech.domain.episode.entity.enums.SpeakerType;
import com.ssafy.fintech.domain.episode.service.EpisodeService;

@SpringBootTest(properties = "spring.profiles.active=test")
@AutoConfigureMockMvc
@DisplayName("EpisodeController")
class EpisodeControllerTest {

	/* ────────── @WithMockMember: UUID를 principal로 갖는 인증 설정 ────────── */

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

	/* ────────────────────────── Test setup ────────────────────────── */

	static final String MEMBER_ID = "00000000-0000-0000-0000-000000000001";

	@Autowired
	MockMvc mockMvc;
	@Autowired
	ObjectMapper objectMapper;

	@MockitoBean
	RedisConnectionFactory redisConnectionFactory;
	@MockitoBean
	AuthRedisRepository authRedisRepository;
	@MockitoBean
	EpisodeService episodeService;

	UUID sessionId;
	UUID episodeId;
	UUID choiceId;

	@BeforeEach
	void setUp() {
		sessionId = UUID.randomUUID();
		episodeId = UUID.randomUUID();
		choiceId = UUID.randomUUID();
	}

	/* ═══════════════════════════════════════════════════════════
	   GET /sessions/{sessionId}/episodes?month=&week=
	   ═══════════════════════════════════════════════════════════ */

	@Nested
	@DisplayName("GET 에피소드 조회 - 정상 케이스")
	class GetEpisodeSuccess {

		@Test
		@WithMockMember
		@DisplayName("STORY 타입 응답 시 200과 result 반환")
		void getEpisode_story_success() throws Exception {
			StoryEpisodeResult result = new StoryEpisodeResult(
				UUID.randomUUID(), "스마트워치의 유혹", List.of(),
				List.of(new StoryChoiceDto(UUID.randomUUID(), "30만원 소비", "지금 바로 구매한다.")));
			EpisodeResponse response = new EpisodeResponse(EpisodeType.STORY, result);

			given(episodeService.getEpisode(any(), eq(sessionId), eq(1), eq(1)))
				.willReturn(response);

			mockMvc.perform(get("/sessions/{sessionId}/episodes", sessionId)
				.param("month", "1")
				.param("week", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.type").value("STORY"))
				.andExpect(jsonPath("$.data.result.title").value("스마트워치의 유혹"));
		}

		@Test
		@WithMockMember
		@DisplayName("QUIZ 타입 응답 시 200과 questions 반환")
		void getEpisode_quiz_success() throws Exception {
			QuizQuestionDto question = new QuizQuestionDto(
				UUID.randomUUID(), 1, "스미싱이란?",
				List.of(new QuizChoiceDto(UUID.randomUUID(), "링크를 클릭한다.")));
			QuizEpisodeResult result = new QuizEpisodeResult(UUID.randomUUID(), "2월 복습 퀴즈", List.of(question));
			EpisodeResponse response = new EpisodeResponse(EpisodeType.QUIZ, result);

			given(episodeService.getEpisode(any(), eq(sessionId), eq(1), eq(0)))
				.willReturn(response);

			mockMvc.perform(get("/sessions/{sessionId}/episodes", sessionId)
				.param("month", "1")
				.param("week", "0"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.type").value("QUIZ"))
				.andExpect(jsonPath("$.data.result.title").value("2월 복습 퀴즈"))
				.andExpect(jsonPath("$.data.result.questions[0].questionText").value("스미싱이란?"));
		}

		@Test
		@WithMockMember
		@DisplayName("SEMINAR 타입 응답 시 200과 seminarTitle·episodeId 반환")
		void getEpisode_seminar_success() throws Exception {
			UUID seminarEpisodeId = UUID.randomUUID();
			SeminarEpisodeResult result = new SeminarEpisodeResult(
				seminarEpisodeId, "스미싱이란 무엇인가요?", "문자 사기 수법 요약", "스미싱은 SMS+피싱의 합성어입니다.");
			EpisodeResponse response = new EpisodeResponse(EpisodeType.SEMINAR, result);

			given(episodeService.getEpisode(any(), eq(sessionId), eq(1), eq(4)))
				.willReturn(response);

			mockMvc.perform(get("/sessions/{sessionId}/episodes", sessionId)
				.param("month", "1")
				.param("week", "4"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.type").value("SEMINAR"))
				.andExpect(jsonPath("$.data.result.seminarTitle").value("스미싱이란 무엇인가요?"))
				.andExpect(jsonPath("$.data.result.episodeId").value(seminarEpisodeId.toString()));
		}

		@Test
		@WithMockMember
		@DisplayName("PROLOGUE 타입 응답 시 200과 scenes 반환")
		void getEpisode_prologue_success() throws Exception {
			SceneDto scene = new SceneDto(1, "office_day", "bgm_intro",
				List.of(new DialogueDto(1, SpeakerType.ME, "안녕하세요, 저는 김싸피예요.", "me_default", "neutral", null)));
			PrologueEpisodeResult result = new PrologueEpisodeResult(UUID.randomUUID(), "금융 생활을 시작하는 나",
				List.of(scene));
			EpisodeResponse response = new EpisodeResponse(EpisodeType.PROLOGUE, result);

			given(episodeService.getEpisode(any(), eq(sessionId), eq(1), eq(0)))
				.willReturn(response);

			mockMvc.perform(get("/sessions/{sessionId}/episodes", sessionId)
				.param("month", "1")
				.param("week", "0"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.type").value("PROLOGUE"))
				.andExpect(jsonPath("$.data.result.title").value("금융 생활을 시작하는 나"))
				.andExpect(jsonPath("$.data.result.scenes[0].dialogues[0].talk").value("안녕하세요, 저는 김싸피예요."));
		}
	}

	@Nested
	@DisplayName("GET 에피소드 조회 - 요청 검증 실패")
	class GetEpisodeRequestValidation {

		@Test
		@DisplayName("인증 없이 요청하면 401")
		void getEpisode_unauthenticated_returns401() throws Exception {
			mockMvc.perform(get("/sessions/{sessionId}/episodes", sessionId)
				.param("month", "1")
				.param("week", "1"))
				.andExpect(status().isUnauthorized());
		}
	}

	@Nested
	@DisplayName("GET 에피소드 조회 - 비즈니스 예외 → HTTP 상태 매핑")
	class GetEpisodeErrorMapping {

		@Test
		@WithMockMember
		@DisplayName("INVALID_EPISODE_PROGRESS → 400")
		void invalidEpisodeProgress_returns400() throws Exception {
			given(episodeService.getEpisode(any(), any(), anyInt(), anyInt()))
				.willThrow(new BusinessException(INVALID_EPISODE_PROGRESS));

			mockMvc.perform(get("/sessions/{sessionId}/episodes", sessionId)
				.param("month", "1")
				.param("week", "1"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_EPISODE_PROGRESS"));
		}

		@Test
		@WithMockMember
		@DisplayName("SESSION_ACCESS_DENIED → 403")
		void sessionAccessDenied_returns403() throws Exception {
			given(episodeService.getEpisode(any(), any(), anyInt(), anyInt()))
				.willThrow(new BusinessException(SESSION_ACCESS_DENIED));

			mockMvc.perform(get("/sessions/{sessionId}/episodes", sessionId)
				.param("month", "1")
				.param("week", "1"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("SESSION_ACCESS_DENIED"));
		}

		@Test
		@WithMockMember
		@DisplayName("EPISODE_NOT_FOUND → 404")
		void episodeNotFound_returns404() throws Exception {
			given(episodeService.getEpisode(any(), any(), anyInt(), anyInt()))
				.willThrow(new BusinessException(EPISODE_NOT_FOUND));

			mockMvc.perform(get("/sessions/{sessionId}/episodes", sessionId)
				.param("month", "1")
				.param("week", "1"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("EPISODE_NOT_FOUND"));
		}

		@Test
		@WithMockMember
		@DisplayName("SESSION_NOT_ACTIVE → 409")
		void sessionNotActive_returns409() throws Exception {
			given(episodeService.getEpisode(any(), any(), anyInt(), anyInt()))
				.willThrow(new BusinessException(SESSION_NOT_ACTIVE));

			mockMvc.perform(get("/sessions/{sessionId}/episodes", sessionId)
				.param("month", "1")
				.param("week", "1"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("SESSION_NOT_ACTIVE"));
		}
	}

	/* ═══════════════════════════════════════════════════════════
	   POST /sessions/{sessionId}/episodes/{episodeId}/choices
	   ═══════════════════════════════════════════════════════════ */

	@Nested
	@DisplayName("POST 스토리 선택지 선택 - 정상 케이스")
	class Success {

		@Test
		@WithMockMember
		@DisplayName("선택 완료 시 200과 응답 바디 반환")
		void chooseStory_success() throws Exception {
			ChoiceResultResponse response = new ChoiceResultResponse(
				-300_000, 200_000,
				List.of(new DialogueDto(1, SpeakerType.ME, "30만원이 사라졌어.", "me_default", "sad",
					"sfx_money_out")));

			given(episodeService.chooseStory(any(), eq(sessionId), eq(episodeId), any()))
				.willReturn(response);

			mockMvc.perform(post("/sessions/{sessionId}/episodes/{episodeId}/choices",
				sessionId, episodeId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new StoryChoiceRequest(choiceId))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value(200))
				.andExpect(jsonPath("$.data.balanceDelta").value(-300_000))
				.andExpect(jsonPath("$.data.balanceAfter").value(200_000))
				.andExpect(jsonPath("$.data.resultDialogues[0].talk").value("30만원이 사라졌어."));
		}
	}

	/* ────────────────────────── 요청 검증 실패 ────────────────────────── */

	@Nested
	@DisplayName("POST 스토리 선택지 선택 - 요청 검증 실패")
	class RequestValidation {

		@Test
		@WithMockMember
		@DisplayName("choiceId가 없으면 400 반환")
		void chooseStory_missingChoiceId_returns400() throws Exception {
			mockMvc.perform(post("/sessions/{sessionId}/episodes/{episodeId}/choices",
				sessionId, episodeId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
				.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("인증 없이 요청하면 401 반환")
		void chooseStory_unauthenticated_returns401() throws Exception {
			mockMvc.perform(post("/sessions/{sessionId}/episodes/{episodeId}/choices",
				sessionId, episodeId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new StoryChoiceRequest(choiceId))))
				.andExpect(status().isUnauthorized());
		}
	}

	/* ────────────────────────── 비즈니스 예외 → HTTP 상태 매핑 ────────────────────────── */

	@Nested
	@DisplayName("POST 스토리 선택지 선택 - 비즈니스 예외 → HTTP 상태 매핑")
	class ErrorMapping {

		@Test
		@WithMockMember
		@DisplayName("SESSION_NOT_FOUND → 404")
		void sessionNotFound_returns404() throws Exception {
			given(episodeService.chooseStory(any(), any(), any(), any()))
				.willThrow(new BusinessException(SESSION_NOT_FOUND));

			mockMvc.perform(post("/sessions/{sessionId}/episodes/{episodeId}/choices",
				sessionId, episodeId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new StoryChoiceRequest(choiceId))))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("SESSION_NOT_FOUND"));
		}

		@Test
		@WithMockMember
		@DisplayName("SESSION_ACCESS_DENIED → 403")
		void sessionAccessDenied_returns403() throws Exception {
			given(episodeService.chooseStory(any(), any(), any(), any()))
				.willThrow(new BusinessException(SESSION_ACCESS_DENIED));

			mockMvc.perform(post("/sessions/{sessionId}/episodes/{episodeId}/choices",
				sessionId, episodeId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new StoryChoiceRequest(choiceId))))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("SESSION_ACCESS_DENIED"));
		}

		@Test
		@WithMockMember
		@DisplayName("ALREADY_ANSWERED → 409")
		void alreadyAnswered_returns409() throws Exception {
			given(episodeService.chooseStory(any(), any(), any(), any()))
				.willThrow(new BusinessException(ALREADY_ANSWERED));

			mockMvc.perform(post("/sessions/{sessionId}/episodes/{episodeId}/choices",
				sessionId, episodeId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new StoryChoiceRequest(choiceId))))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("ALREADY_ANSWERED"));
		}

		@Test
		@WithMockMember
		@DisplayName("CHOICE_NOT_FOUND → 404")
		void choiceNotFound_returns404() throws Exception {
			given(episodeService.chooseStory(any(), any(), any(), any()))
				.willThrow(new BusinessException(CHOICE_NOT_FOUND));

			mockMvc.perform(post("/sessions/{sessionId}/episodes/{episodeId}/choices",
				sessionId, episodeId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new StoryChoiceRequest(choiceId))))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("CHOICE_NOT_FOUND"));
		}

		@Test
		@WithMockMember
		@DisplayName("INVALID_CHOICE_FOR_EPISODE → 400")
		void invalidChoiceForEpisode_returns400() throws Exception {
			given(episodeService.chooseStory(any(), any(), any(), any()))
				.willThrow(new BusinessException(INVALID_CHOICE_FOR_EPISODE));

			mockMvc.perform(post("/sessions/{sessionId}/episodes/{episodeId}/choices",
				sessionId, episodeId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new StoryChoiceRequest(choiceId))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_CHOICE_FOR_EPISODE"));
		}
	}
}
