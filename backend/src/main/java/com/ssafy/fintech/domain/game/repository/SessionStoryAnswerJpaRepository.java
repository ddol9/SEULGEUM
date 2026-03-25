package com.ssafy.fintech.domain.game.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ssafy.fintech.domain.game.entity.SessionStoryAnswer;
import com.ssafy.fintech.domain.game.entity.SessionStoryAnswerId;

interface SessionStoryAnswerJpaRepository extends JpaRepository<SessionStoryAnswer, SessionStoryAnswerId> {}
