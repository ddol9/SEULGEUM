package com.ssafy.fintech.domain.game.repository;

import java.util.List;

import com.ssafy.fintech.domain.game.entity.SessionStoryAnswer;

public interface SessionStoryAnswerRepository {

	List<SessionStoryAnswer> saveAll(List<SessionStoryAnswer> answers);
}
