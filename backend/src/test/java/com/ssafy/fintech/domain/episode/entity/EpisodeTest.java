package com.ssafy.fintech.domain.episode.entity;

import static com.ssafy.fintech.common.exception.value.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.ssafy.fintech.common.exception.BusinessException;
import com.ssafy.fintech.domain.episode.entity.enums.EpisodeType;

class EpisodeTest {

	@Test
	void 에피소드_주차는_0부터_4까지_허용한다() {
		// given // when
		Episode zeroWeekEpisode = Episode.builder()
			.episodeKey("episode-1w-intro")
			.month(1)
			.week(0)
			.title("인트로")
			.episodeType(EpisodeType.STORY)
			.build();

		Episode fourthWeekEpisode = Episode.builder()
			.episodeKey("episode-1w-learning")
			.month(1)
			.week(4)
			.title("학습")
			.episodeType(EpisodeType.SEMINAR)
			.build();

		// then
		assertThat(zeroWeekEpisode.getWeek()).isEqualTo(0);
		assertThat(fourthWeekEpisode.getWeek()).isEqualTo(4);
	}

	@Test
	void 에피소드_주차가_범위를_벗어나면_예외가_발생한다() {
		// when // then
		assertThatThrownBy(() -> Episode.builder()
			.episodeKey("episode-invalid")
			.month(1)
			.week(5)
			.title("잘못된 주차")
			.episodeType(EpisodeType.STORY)
			.build())
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(INVALID_EPISODE_WEEK);
	}

	@Test
	void 에피소드_월이_범위를_벗어나면_예외가_발생한다() {
		assertThatThrownBy(() -> Episode.builder()
			.episodeKey("episode-invalid")
			.month(0)
			.week(1)
			.title("잘못된 월")
			.episodeType(EpisodeType.STORY)
			.build())
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(INVALID_EPISODE_MONTH);
	}

	@Test
	void 에피소드_키가_비어있으면_예외가_발생한다() {
		assertThatThrownBy(() -> Episode.builder()
			.episodeKey(" ")
			.month(1)
			.week(1)
			.title("제목")
			.episodeType(EpisodeType.STORY)
			.build())
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("episodeKey must not be blank");
	}

	@Test
	void 에피소드_제목이_비어있으면_일반_예외가_발생한다() {
		assertThatThrownBy(() -> Episode.builder()
			.episodeKey("episode-key")
			.month(1)
			.week(1)
			.title(" ")
			.episodeType(EpisodeType.STORY)
			.build())
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("title must not be blank");
	}

	@Test
	void 에피소드_타입이_null이면_예외가_발생한다() {
		assertThatThrownBy(() -> Episode.builder()
			.episodeKey("episode-key")
			.month(1)
			.week(1)
			.title("제목")
			.episodeType(null)
			.build())
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(INVALID_EPISODE_TYPE);
	}

	@Test
	void 에피소드_타입을_null로_변경하면_예외가_발생한다() {
		Episode episode = Episode.builder()
			.episodeKey("episode-key")
			.month(1)
			.week(1)
			.title("제목")
			.episodeType(EpisodeType.STORY)
			.build();

		assertThatThrownBy(() -> episode.changeEpisodeType(null))
			.isInstanceOf(BusinessException.class)
			.extracting("errorCode")
			.isEqualTo(INVALID_EPISODE_TYPE);
	}
}
