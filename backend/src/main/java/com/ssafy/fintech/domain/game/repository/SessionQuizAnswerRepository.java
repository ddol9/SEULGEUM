package com.ssafy.fintech.domain.game.repository;

import java.util.List;

import com.ssafy.fintech.domain.game.entity.SessionQuizAnswer;

public interface SessionQuizAnswerRepository {

	List<SessionQuizAnswer> saveAll(List<SessionQuizAnswer> answers);
}
