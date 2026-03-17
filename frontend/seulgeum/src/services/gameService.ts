/**
 * gameService.ts
 * API 인터페이스 정의 + 실제 호출 구현체
 * 현재는 mock 구현체를 사용하며, API 스펙 확정 후 이 파일의 함수 내부만 교체한다.
 */

import type {
  EpisodeContent,
  ChoiceResult,
  Quiz,
  QuizAnswerResult,
  LearningContent,
  GameSession,
} from '@/types/game';

import {
  mockCreateSession,
  mockResumeSession,
  mockGetEpisode,
  mockPostChoice,
  mockGetQuizList,
  mockPostQuizAnswer,
  mockGetLearningContent,
  mockCompleteWeek,
} from './gameService.mock.ts';

// ──────────────────────────────────────────────────────────
// 1. 게임 세션
// ──────────────────────────────────────────────────────────

/** 1-1. 새 게임 세션 생성 (닉네임·성별 정보 전달) */
export async function createSession(params: {
  nickname: string;
  gender: 'male' | 'female';
}): Promise<GameSession> {
  return mockCreateSession(params);
}

/** 1-2. 이어서하기 — 진행 위치 조회 */
export async function resumeSession(): Promise<GameSession> {
  return mockResumeSession();
}

// ──────────────────────────────────────────────────────────
// 2-0. 퀴즈 (2~6월 0주차)
// ──────────────────────────────────────────────────────────

export async function getQuizList(month: number): Promise<Quiz[]> {
  return mockGetQuizList(month);
}

export async function postQuizAnswer(params: {
  quizId: number;
  selectedIndex: number;
}): Promise<QuizAnswerResult> {
  return mockPostQuizAnswer(params);
}

// ──────────────────────────────────────────────────────────
// 2-1. 에피소드 조회 (1~3주차)
// ──────────────────────────────────────────────────────────

export async function getEpisode(params: {
  month: number;
  week: number;
  episodeIndex: number; // 0~2
}): Promise<EpisodeContent> {
  return mockGetEpisode(params);
}

// ──────────────────────────────────────────────────────────
// 2-2. 선택지 제출
// ──────────────────────────────────────────────────────────

export async function postChoice(params: {
  episodeId: number;
  choiceId: number;
}): Promise<ChoiceResult> {
  return mockPostChoice(params);
}

// ──────────────────────────────────────────────────────────
// 2-3. 4주차 학습 내용
// ──────────────────────────────────────────────────────────

export async function getLearningContent(month: number): Promise<LearningContent> {
  return mockGetLearningContent(month);
}

// ──────────────────────────────────────────────────────────
// 2-4. 주차 완료 갱신
// ──────────────────────────────────────────────────────────

export async function completeWeek(params: {
  month: number;
  week: number;
}): Promise<void> {
  return mockCompleteWeek(params);
}
