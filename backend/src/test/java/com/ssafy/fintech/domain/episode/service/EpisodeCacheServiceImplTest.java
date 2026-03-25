package com.ssafy.fintech.domain.episode.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ssafy.fintech.domain.episode.dto.response.CachedStoryAnswerDto;
import com.ssafy.fintech.domain.episode.entity.enums.ReportCategory;
import com.ssafy.fintech.domain.episode.repository.SessionBalanceRedisRepository;
import com.ssafy.fintech.domain.episode.repository.StoryAnswerRedisRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("EpisodeCacheServiceImpl - Redis 캐시 관리")
class EpisodeCacheServiceImplTest {

	@InjectMocks
	EpisodeCacheServiceImpl episodeCacheService;

	@Mock
	StoryAnswerRedisRepository storyAnswerRedisRepository;
	@Mock
	SessionBalanceRedisRepository sessionBalanceRedisRepository;

	UUID sessionId;
	UUID episodeId;
	UUID choiceId;

	String balanceKey;
	String answerKey;
	String pendingKey;

	@BeforeEach
	void setUp() {
		sessionId = UUID.randomUUID();
		episodeId = UUID.randomUUID();
		choiceId = UUID.randomUUID();

		balanceKey = "wb:session:" + sessionId + ":balance";
		answerKey = "wb:session:" + sessionId + ":answer:" + episodeId;
		pendingKey = "wb:session:" + sessionId + ":pending";
	}

	@Nested
	@DisplayName("잔액 관리")
	class Balance {

		@Test
		@DisplayName("캐시에 잔액이 있으면 Redis 값 반환 (SETNX 실패 → getBalance 호출)")
		void getOrInitBalance_whenCached_returnsCachedValue() {
			given(sessionBalanceRedisRepository.initBalanceIfAbsent(balanceKey, 500_000)).willReturn(false);
			given(sessionBalanceRedisRepository.getBalance(balanceKey)).willReturn("350000");

			int result = episodeCacheService.getOrInitBalance(sessionId, 500_000);

			assertThat(result).isEqualTo(350_000);
		}

		@Test
		@DisplayName("캐시에 잔액이 없으면 SETNX로 원자적 초기화 후 fallback 반환")
		void getOrInitBalance_whenNotCached_initializesAndReturns() {
			given(sessionBalanceRedisRepository.initBalanceIfAbsent(balanceKey, 500_000)).willReturn(true);

			int result = episodeCacheService.getOrInitBalance(sessionId, 500_000);

			assertThat(result).isEqualTo(500_000);
			then(sessionBalanceRedisRepository).should(never()).getBalance(any());
		}

		@Test
		@DisplayName("delta 적용 후 새 잔액 반환")
		void applyBalanceDelta_returnsNewBalance() {
			given(sessionBalanceRedisRepository.incrementBalance(balanceKey, -300_000)).willReturn(200_000L);

			int result = episodeCacheService.applyBalanceDelta(sessionId, -300_000);

			assertThat(result).isEqualTo(200_000);
		}

		@Test
		@DisplayName("양수 delta(소득) 적용 시 잔액 증가")
		void applyBalanceDelta_positiveIncome() {
			given(sessionBalanceRedisRepository.incrementBalance(balanceKey, 50_000)).willReturn(550_000L);

			int result = episodeCacheService.applyBalanceDelta(sessionId, 50_000);

			assertThat(result).isEqualTo(550_000);
		}
	}

	@Nested
	@DisplayName("선택 답안 캐시")
	class AnswerCache {

		@Test
		@DisplayName("cacheStoryAnswer 호출 시 answerKey·pendingKey로 Redis에 저장하고 true 반환")
		void cacheStoryAnswer_savesToRedis() {
			given(storyAnswerRedisRepository.saveStoryAnswer(answerKey, pendingKey, episodeId, choiceId,
				-300_000, ReportCategory.IMPULSE, "ep_key", "설명")).willReturn(true);

			boolean result = episodeCacheService.cacheStoryAnswer(
				sessionId, episodeId, choiceId, -300_000, ReportCategory.IMPULSE, "ep_key", "설명");

			assertThat(result).isTrue();
			then(storyAnswerRedisRepository).should()
				.saveStoryAnswer(answerKey, pendingKey, episodeId, choiceId,
					-300_000, ReportCategory.IMPULSE, "ep_key", "설명");
		}

		@Test
		@DisplayName("답안이 캐시에 있으면 hasAnswer true")
		void hasAnswer_whenExists_returnsTrue() {
			given(storyAnswerRedisRepository.hasAnswer(answerKey)).willReturn(true);

			assertThat(episodeCacheService.hasAnswer(sessionId, episodeId)).isTrue();
		}

		@Test
		@DisplayName("답안이 캐시에 없으면 hasAnswer false")
		void hasAnswer_whenNotExists_returnsFalse() {
			given(storyAnswerRedisRepository.hasAnswer(answerKey)).willReturn(false);

			assertThat(episodeCacheService.hasAnswer(sessionId, episodeId)).isFalse();
		}

		@Test
		@DisplayName("pending 목록이 비어 있으면 빈 리스트 반환")
		void getAnswers_whenEmpty_returnsEmptyList() {
			given(storyAnswerRedisRepository.getPendingEpisodeIds(pendingKey)).willReturn(List.of());

			assertThat(episodeCacheService.getAnswers(sessionId)).isEmpty();
			then(storyAnswerRedisRepository).should(never()).findAnswer(any(), any());
		}

		@Test
		@DisplayName("pending 목록이 있으면 각 에피소드의 답안을 조합하여 반환")
		void getAnswers_returnsAnswers() {
			CachedStoryAnswerDto dto = new CachedStoryAnswerDto(
				episodeId, choiceId, -300_000, ReportCategory.IMPULSE, "ep_key", "설명");

			given(storyAnswerRedisRepository.getPendingEpisodeIds(pendingKey))
				.willReturn(List.of(episodeId.toString()));
			given(storyAnswerRedisRepository.findAnswer(answerKey, episodeId))
				.willReturn(Optional.of(dto));

			List<CachedStoryAnswerDto> results = episodeCacheService.getAnswers(sessionId);

			assertThat(results).hasSize(1);
			assertThat(results.get(0).episodeId()).isEqualTo(episodeId);
			assertThat(results.get(0).balanceDelta()).isEqualTo(-300_000);
			assertThat(results.get(0).reportCategory()).isEqualTo(ReportCategory.IMPULSE);
		}

		@Test
		@DisplayName("답안 캐시가 누락된 에피소드는 결과에서 제외됨")
		void getAnswers_skipsMissingAnswerCache() {
			UUID missingEpisodeId = UUID.randomUUID();
			String missingAnswerKey = "wb:session:" + sessionId + ":answer:" + missingEpisodeId;

			given(storyAnswerRedisRepository.getPendingEpisodeIds(pendingKey))
				.willReturn(List.of(missingEpisodeId.toString()));
			given(storyAnswerRedisRepository.findAnswer(missingAnswerKey, missingEpisodeId))
				.willReturn(Optional.empty());

			assertThat(episodeCacheService.getAnswers(sessionId)).isEmpty();
		}
	}

	@Nested
	@DisplayName("세션 캐시 삭제")
	class ClearSession {

		@Test
		@DisplayName("clearSession 호출 시 답안 캐시와 잔액 캐시 모두 삭제")
		void clearSession_deletesAllCacheEntries() {
			given(storyAnswerRedisRepository.getPendingEpisodeIds(pendingKey))
				.willReturn(List.of(episodeId.toString()));

			episodeCacheService.clearSession(sessionId);

			then(storyAnswerRedisRepository).should()
				.deleteAnswers(pendingKey, List.of(answerKey));
			then(sessionBalanceRedisRepository).should()
				.deleteBalance(balanceKey);
		}

		@Test
		@DisplayName("pending 목록이 비어 있어도 잔액 캐시는 삭제됨")
		void clearSession_whenNoPending_stillDeletesBalance() {
			given(storyAnswerRedisRepository.getPendingEpisodeIds(pendingKey))
				.willReturn(List.of());

			episodeCacheService.clearSession(sessionId);

			then(storyAnswerRedisRepository).should().deleteAnswers(pendingKey, List.of());
			then(sessionBalanceRedisRepository).should().deleteBalance(balanceKey);
		}
	}
}
