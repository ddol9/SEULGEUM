package com.ssafy.fintech.domain.episode.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ssafy.fintech.domain.episode.dto.response.CachedStoryAnswerDto;
import com.ssafy.fintech.domain.episode.entity.enums.ReportCategory;

/**
 * Redis Write-Behind 패턴 서비스.
 *
 * 에피소드 선택 시 DB 쓰기 없이 Redis에만 임시 저장하고,
 * 세이브 포인트 호출 시 DB에 일괄 반영한다.
 *
 * [Redis Key 구조]
 * wb:session:{sessionId}:balance              → String (현재 잔액, 선택 delta 누적)
 * wb:session:{sessionId}:answer:{episodeId}   → Hash (choiceId, balanceDelta, reportCategory, episodeKey, description)
 * wb:session:{sessionId}:pending              → List<episodeId> (선택 완료된 에피소드 순서 보장)
 */
public interface EpisodeCacheService {

	/**
	 * 스토리 선택 결과를 Redis에 캐시한다. (DB 쓰기 없음)
	 *
	 * @return true = 새로 저장됨 (첫 제출), false = 이미 존재함 (중복 제출)
	 */
	boolean cacheStoryAnswer(
		UUID sessionId,
		UUID episodeId,
		UUID choiceId,
		int balanceDelta,
		ReportCategory reportCategory,
		String episodeKey,
		String description);

	/**
	 * Redis에 저장된 잔액을 반환한다.
	 * Redis에 값이 없으면 fallbackBalance로 초기화 후 반환한다.
	 */
	int getOrInitBalance(UUID sessionId, int fallbackBalance);

	/**
	 * Redis 잔액에 delta를 더하고 결과를 반환한다.
	 */
	int applyBalanceDelta(UUID sessionId, int delta);

	/**
	 * 해당 에피소드에 대한 선택이 Redis에 캐시되어 있는지 확인한다.
	 */
	boolean hasAnswer(UUID sessionId, UUID episodeId);

	/**
	 * 해당 에피소드의 캐시된 선택 데이터를 반환한다.
	 */
	Optional<CachedStoryAnswerDto> findAnswer(UUID sessionId, UUID episodeId);

	/**
	 * 이미 캐시된 선택을 새 선택으로 교체한다. (이탈 후 재시도 시 사용)
	 * pending 리스트에는 추가하지 않는다 (이미 존재하므로).
	 */
	void overwriteCachedStoryAnswer(
		UUID sessionId,
		UUID episodeId,
		UUID choiceId,
		int balanceDelta,
		ReportCategory reportCategory,
		String episodeKey,
		String description);

	/**
	 * 해당 세션의 모든 캐시된 선택 데이터를 반환한다. (Redis 삭제 없음)
	 */
	List<CachedStoryAnswerDto> getAnswers(UUID sessionId);

	/**
	 * 해당 세션의 모든 Redis 캐시를 삭제한다.
	 */
	void clearSession(UUID sessionId);
}
