# 게임 인트로 화면 설계 및 구현 문서

## 1. 개요

이 문서는 **슬기로운 금융생활** 서비스의 시뮬레이션 게임 인트로 흐름의 설계 원칙, 컴포넌트 구조, 상태 관리 방식을 기록합니다.

---

## 2. 화면 흐름

총 10단계 (이름 설정 → 성별 설정 → 스토리 슬라이드 8장)

```
[홈 화면 - "새로 시작하기" 클릭]
       ↓
[Step 0] 이름 설정       (밝은 파란색 전체화면)
       ↓
[Step 1] 성별 설정       (밝은 파란색 전체화면)
       ↓
[Step 2] 슬라이드 1/8 - 상황 설정
[Step 3] 슬라이드 2/8 - 목표 등장
[Step 4] 슬라이드 3/8 - 현재 상태    (진한 네이비 전체화면)
[Step 5] 슬라이드 4/8 - 핵심 목표
[Step 6] 슬라이드 5/8 - 게임 규칙
[Step 7] 슬라이드 6/8 - 플레이 방식
[Step 8] 슬라이드 7/8 - 중요한 힌트
[Step 9] 슬라이드 8/8 - 시작 (녹색 "게임 시작!" 버튼)
       ↓
[게임 플레이 화면 - phase: 'playing']
```

---

## 3. 파일 구조

```
src/
├── types/
│   └── game.ts                          # GamePhase, Gender 타입
├── stores/
│   └── useGameStore.ts                  # 게임 상태 관리 (Zustand)
├── components/
│   └── game/
│       ├── intro/
│       │   ├── introSlideData.ts        # 8장 슬라이드 콘텐츠 데이터
│       │   ├── ProgressBar.tsx          # 상단 진행 바 ("N / 8" + 채워지는 바)
│       │   ├── DotIndicator.tsx         # 하단 점 인디케이터 (● ● ○ ...)
│       │   └── IntroSlide.tsx           # 슬라이드 공통 레이아웃 컴포넌트
│       └── setup/
│           ├── SetupStepIndicator.tsx   # ① — ② 단계 표시기
│           ├── NameStep.tsx             # 이름 입력 화면
│           └── GenderStep.tsx          # 성별 선택 화면
├── pages/
│   └── GameIntro.tsx                    # 인트로 전체 오케스트레이션 페이지
└── App.tsx                              # phase 상태에 따른 화면 분기 추가
```

---

## 4. 상태 관리 (`useGameStore`)

Zustand v5 (no persist — 게임 진행 상태는 세션 내에서만 유지)

| 상태 필드 | 타입 | 설명 |
|-----------|------|------|
| `phase` | `'idle' \| 'intro' \| 'playing' \| 'ended'` | 전체 게임 단계 |
| `introStep` | `number` (0~9) | 현재 인트로 단계 인덱스 |
| `characterName` | `string` | 사용자가 입력한 캐릭터 이름 |
| `gender` | `'male' \| 'female' \| null` | 선택한 성별 |

### 헬퍼 함수

| 함수 | 설명 |
|------|------|
| `getIntroKind(step)` | step → `'name' \| 'gender' \| 'slide'` |
| `getSlideIndex(step)` | step(2~9) → 0~7 슬라이드 인덱스 |

### 화면 분기 로직 (App.tsx)

```
phase === 'intro'   → <GameIntro /> (전체화면, Navbar 없음)
phase === 'playing' → 게임 플레이 화면 (구현 예정)
기타                → 기존 홈/리포트 화면 + Navbar
```

---

## 5. 재사용 컴포넌트 설계

### `ProgressBar`
- `current / total` 숫자 + 채워지는 가로 바
- `role="progressbar"` + aria 속성으로 스크린리더 지원
- 500ms ease-out 트랜지션으로 부드럽게 증가

### `DotIndicator`
- 활성 점은 `w-6 h-2.5` (pill형), 비활성은 `w-2.5 h-2.5` (원형)
- `role="tablist"` + `aria-selected`로 위치 파악 지원

### `IntroSlide`
- `key={introStep}` → step 변경 시 fade-in 애니메이션 자동 재실행
- `TextLine` 타입 4종 처리: `simple / part / fullHighlight / spacer`
- `aria-live="polite"` + `aria-label` 적용

### `SetupStepIndicator`
- 완료된 단계: 흰색 배경 + 파란 숫자
- 미진행 단계: 투명 배경 + 흐린 흰 숫자
- `aria-current="step"` 으로 현재 위치 명시

---

## 6. 경계선 지능인을 위한 디자인 원칙 적용

| 원칙 | 적용 내용 |
|------|-----------|
| **인지 부하 감소 (외재적 부하 제거)** | 화면당 단 하나의 주요 정보, 단 하나의 버튼 |
| **점진적 공개 (Progressive Disclosure)** | 슬라이드 1장씩 순서대로 노출, 되돌아가기 없음 |
| **이중 부호화 (Dual Coding)** | 모든 슬라이드에 아이콘 + 텍스트 병기 |
| **시각적 이정표 (Signposting)** | 상단 진행 바 ("N / 8" + 채우기), 하단 점 인디케이터 |
| **선형적 흐름** | 비선형 분기 없음, 예측 가능한 단방향 진행 |
| **짧고 명확한 문장** | 한 줄에 하나의 개념, 쉬운 우리말 |
| **강조 표현** | 핵심 숫자·단어는 `text-seulgeum-blue font-extrabold` |
| **충분한 여백** | `space-y-2.5`, 카드 내 상하 `py-8` 패딩 |
| **큰 터치 영역** | 버튼 `py-3.5` (최소 48px 이상) |
| **즉각 피드백** | 버튼 비활성 시 `bg-blue-300 cursor-not-allowed`, 성별 선택 시 즉시 테두리·배경 변화 |
| **오류 예방** | 이름·성별 미입력 시 버튼 disabled |
| **예측 가능한 UI 관습** | 진행 버튼 항상 카드 하단 중앙, chevron 아이콘으로 방향 명시 |
| **과도한 움직임 제거** | 슬라이드 전환 시 `fade-in slide-in-from-bottom-3` 미세 애니메이션만 사용 |

---

## 7. 디자인 스펙

### 색상

| 요소 | 색상 |
|------|------|
| 캐릭터 설정 배경 | `from-blue-500 to-blue-600` (밝은 파란 그라디언트) |
| 스토리 슬라이드 배경 | `from-[#1B2847] to-[#1e3461]` (진한 네이비 그라디언트) |
| 카드 배경 | `bg-white` |
| 일반 버튼 | `bg-seulgeum-blue` (#3B82F6) |
| 마지막 버튼 (게임 시작) | `bg-green-500` |
| 강조 텍스트 | `text-seulgeum-blue font-extrabold` |

### 슬라이드별 아이콘 색상

| 슬라이드 | 아이콘 | 배경색 |
|---------|--------|--------|
| 상황 설정 | `Home` | `bg-blue-500` |
| 목표 등장 | `Laptop` | `bg-purple-500` |
| 현재 상태 | `Link2` | `bg-green-500` |
| 핵심 목표 | `Target` | `bg-red-500` |
| 게임 규칙 | `AlertCircle` | `bg-orange-500` |
| 플레이 방식 | `Sparkles` | `bg-indigo-500` |
| 중요한 힌트 | `Lightbulb` | `bg-amber-500` |
| 시작 | `Play` | `bg-green-500` |

---

## 8. 기술 스택

| 항목 | 버전 | 비고 |
|------|------|------|
| React | 19.2.0 | |
| TypeScript | ~5.9.3 | |
| Tailwind CSS | 4.2.1 | v4 문법 (`bg-linear-to-b`, `@theme` 등) |
| Zustand | 5.0.11 | persist 없음 (게임 상태 세션 한정) |
| lucide-react | 0.577.0 | 슬라이드 아이콘 + UI 아이콘 |
| tailwindcss-animate | 1.0.7 | `animate-in fade-in slide-in-from-bottom-3` |

---

## 9. 향후 개선 사항

- [ ] 게임 플레이 화면(`phase: 'playing'`) 구현
- [ ] 슬라이드 뒤로 가기 지원 (현재는 단방향)
- [ ] Framer Motion 도입 시 더 풍부한 슬라이드 전환 애니메이션 적용 가능
- [ ] 텍스트 음성 지원(TTS) 연동으로 청각 채널 추가 활용
- [ ] 모바일 최적화 추가 테스트
