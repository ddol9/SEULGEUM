# 통합 문서 관리 전략 (Documentation Strategy)

<role_definition>
이 문서는 슬기로운 금융생활 프로젝트의 모든 문서 작성자를 위한 통합 문서 관리 전략입니다. 기획서(PRD), 아키텍처 문서(ERD), 개발 가이드 등 모든 문서의 구조화, 네이밍, 버전 관리 규칙을 정의하며, 멀티 AI 에이전트 협업 환경에서의 문서 충돌 방지 전략을 제시합니다.
</role_definition>

## Critical Rules - 문서 관리 필수 규칙

<rule id="1" category="principles" severity="critical">
## 1. 핵심 원칙

**RULE**: 모든 프로젝트 문서는 **단일 진실 공급원(Single Source of Truth)**, **번호 기반 정렬**, **에이전트 중립적 콘텐츠** 원칙을 따릅니다.

**WHY**:
- **단일 진실 공급원**: 문서 중복과 불일치 방지, 최신 정보 접근 용이
- **번호 기반 정렬**: 읽는 순서와 중요도를 시각적으로 표현, 온보딩 효율성 향상
- **에이전트 중립적 콘텐츠**: AI 도구에 독립적인 문서 구조로 장기적 유지보수성 확보


### 1.1. 번호 기반 정렬 (Ordered by Number)

**RULE**: 폴더와 파일명에 번호를 매겨 읽는 순서와 중요도를 강제합니다.

<example type="correct">
```text
# ✅ GOOD: 번호로 읽는 순서 강제
docs/
├── 00_ONBOARDING/      # ← 1순위: 먼저 읽어야 함
├── 10_PLANNING/        # ← 2순위
└── 20_ARCHITECTURE/    # ← 3순위
```
</example>

---

<rule id="2" category="structure" severity="critical">
## 2. 디렉토리 구조 설계

**RULE**: Root `docs/`를 계층형 + 번호 매기기 방식으로 구성하며, 00-90 범위의 번호를 사용합니다.

<example type="correct">
```text
docs/
├── 00_ONBOARDING/              # 프로젝트 진입점, 컨벤션, 환경 설정 가이드
│   ├── CONVENTION.md           # Git, MR, Issue 규칙, 기술 스택
│   ├── CODING_STANDARD.md      # 백엔드 코딩 표준
│   ├── TESTING_POLICY.md       # 테스트 정책
│   └── GUIDE_COMMIT.md         # 커밋 분리 가이드
│
├── 10_PLANNING/                # 기획, 요구사항
│   └── 요구사항.md
│
├── 20_ARCHITECTURE/            # 시스템 설계, DB, 인프라
│   ├── API.md                  # API 명세서
│   ├── ERD.md                  # 데이터베이스 스키마
│   ├── PROJECT_STRUCTURE.md    # 프로젝트 패키지 구조
│   └── RESPONSE_EXCEPTION.md  # 공통 응답/예외 처리 구조
│
├── 30_MODULES/                 # 기능 구현 완료 후 모듈별 상세 문서
│   ├── BE/                     # 백엔드 구현 문서
│   │   ├── {Domain}/           # 도메인별 폴더 (Session, Episode, Auth 등)
│   │   │   ├── IMPLEMENTATION_*.md    # 구현 내용 및 의사결정
│   │   │   ├── TROUBLESHOOTING_*.md   # 트러블슈팅 기록
│   │   │   └── CHANGELOG_*.md         # 변경 이력
│   ├── FE/                     # 프론트엔드 구현 문서
│   └── AI/                     # AI 서버 구현 문서
│
├── 90_AGENTS/                  # AI 에이전트 전용 구역 (Context, Rules)
│   ├── COMMON_RULES.md         # 모든 AI가 준수해야 할 공통 규칙
│   └── CLAUDE.md               # Claude 전용 컨텍스트
│
└── 99_ARCHIVE/                 # 더 이상 유효하지 않은 문서 (삭제 대신 보관)
```
</example>

**번호 범위 규칙:**
- `00-09`: 온보딩 및 기본 규칙
- `10-19`: 기획 및 요구사항
- `20-29`: 아키텍처 및 설계
- `30-89`: 모듈별 상세 문서 (구현 완료 후 작성)
- `90-98`: AI 에이전트 전용
- `99`: 아카이브
</rule>

---

<rule id="3" category="modules" severity="high">
## 3. 30_MODULES 작성 규칙

**RULE**: `docs/30_MODULES/` 하위 문서는 **기능 구현이 완료된 후** 작성합니다. 구현 전에 작성하지 않습니다.

**언제 작성하나**:
- 새로운 기능 구현 완료 후
- 트러블슈팅 해결 후
- API 변경사항 발생 시 (팀 내 공유 목적)
- 중요한 의사결정이 있었을 때

**파일 네이밍 컨벤션**:

| 접두사 | 용도 | 예시 |
|--------|------|------|
| `IMPLEMENTATION_` | 구현 내용 및 의사결정 | `IMPLEMENTATION_GAME_SESSION_CREATE.md` |
| `TROUBLESHOOTING_` | 트러블슈팅 기록 | `TROUBLESHOOTING_REDIS_CONNECTION.md` |
| `CHANGELOG_` | 변경 이력 | `CHANGELOG_SESSION_API.md` |
| `API_` | 모듈별 API 변경 공유 | `API_SESSION_CHANGES.md` |

**폴더 구조 예시** (구현 후 채워질 모습):
```text
docs/30_MODULES/BE/
├── Auth/
│   └── IMPLEMENTATION_OAUTH2_LOGIN.md
├── Session/
│   ├── IMPLEMENTATION_GAME_SESSION.md
│   └── TROUBLESHOOTING_REDIS_SAVEPOINT.md
├── Episode/
│   └── IMPLEMENTATION_EPISODE_QUERY.md
└── Report/
    └── IMPLEMENTATION_AI_REPORT_GENERATION.md
```

**구현 문서 필수 템플릿** (COMMON_RULES.md 참조):
```markdown
### Background / Context
(필수) 왜 이 구현이 필요했는가

### Decision
(필수) 최종 선택한 구현 방식

### Why (권장)
대안 비교, 선택 이유

### Caution (권장)
실패 케이스, 보안, 성능, 주의사항

### Test Plan (권장)
검증 방법, 핵심 테스트 케이스
```
</rule>

---

<rule id="4" category="agents" severity="high">
## 4. `90_AGENTS/` 폴더 활용

**RULE**: AI 에이전트는 `90_AGENTS/COMMON_RULES.md`를 반드시 읽고 `CLAUDE.md`를 참조하여 작업합니다.

```text
docs/90_AGENTS/
├── COMMON_RULES.md     # ← 모든 AI가 준수해야 할 공통 규칙 (헌법)
└── CLAUDE.md           # ← Claude 전용 컨텍스트 및 워크플로우
```
</rule>

---

<rule id="5" category="duplication" severity="high">
## 5. 중복 문서 관리 전략

**RULE**: `00_ONBOARDING` 폴더의 문서 내용이 다른 폴더(예: `20_ARCHITECTURE`, `30_MODULES`)의 내용과 중복되는 경우, **`00_ONBOARDING` 문서를 간소화하고 원본 문서를 참조(링크)하도록 작성**합니다.

**WHY**: 정보의 중복 정의를 피하고, 상세 내용은 해당 도메인/모듈 폴더에서 관리하여 유지보수성을 높입니다. 온보딩 문서는 인덱스 역할을 수행합니다.
</rule>
