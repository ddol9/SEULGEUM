# MultipleBagFetchException — 세미나 계층 조회 문제 분석 및 해결

## 1. 문제 현상

코드 리뷰에서 `SeminarJpaRepository`의 `@EntityGraph` 사용 방식이 지적되었다.

```java
// 문제가 된 코드 (수정 전)
@EntityGraph(attributePaths = {"sections", "sections.slidePoints", "sections.slidePoints.slideItems"})
@Query("SELECT s FROM Seminar s WHERE s.episodeId = :episodeId")
Optional<Seminar> findWithSectionsByEpisodeId(@Param("episodeId") UUID episodeId);
```

이 코드는 **런타임에 `MultipleBagFetchException`을 발생**시키거나,
실제로 예외가 발생하지 않더라도 **카테시안 곱(Cartesian Product)에 의한 데이터 폭발** 문제를 일으킨다.

---

## 2. 원인 분석

### 2-1. Hibernate의 "Bag" 개념

Hibernate는 Java `List`를 **Bag** 컬렉션으로 취급한다.
Bag은 **순서 없이 중복을 허용하는 컬렉션**으로, Hibernate 내부에서는 `PersistentBag`으로 표현된다.

> `Set`은 Hibernate가 중복 제거 후 올바르게 처리할 수 있지만,
> `List`(Bag)는 중복 행이 섞이면 어느 것이 어떤 엔티티에 속하는지 구별할 수 없다.

### 2-2. 왜 여러 Bag을 동시에 fetch하면 안 되는가

`@EntityGraph`로 세 수준의 컬렉션을 한 번에 JOIN하면 Hibernate는 다음과 같은 SQL을 생성한다.

```sql
SELECT s.*, sec.*, sp.*, si.*
FROM seminars s
LEFT JOIN seminar_sections   sec ON sec.episode_id    = s.episode_id
LEFT JOIN seminar_slide_points sp ON sp.section_id    = sec.id
LEFT JOIN seminar_slide_items  si ON si.slide_point_id = sp.id
WHERE s.episode_id = ?
```

결과 행 수는 `sections 수 × slidePoints 수 × slideItems 수`로 폭발적으로 증가한다.

| 데이터 | 개수 |
|--------|------|
| sections | 3 |
| slidePoints (section당) | 4 |
| slideItems (slidePoint당) | 5 |
| **조회 결과 행 수** | **3 × 4 × 5 = 60행** |

Hibernate는 이 60개 행을 올바르게 역정규화(de-duplicate)할 수 없기 때문에
두 개 이상의 Bag을 동시에 EAGER fetch하는 것을 **원천 차단**하며 예외를 던진다.

```
org.hibernate.loader.MultipleBagFetchException:
  cannot simultaneously fetch multiple bags: [sections, sections.slidePoints, sections.slidePoints.slideItems]
```

### 2-3. 우리 코드의 구조

```
Seminar
  └── List<SeminarSection> sections          ← Bag #1
        └── List<SeminarSlidePoint> slidePoints  ← Bag #2
              └── List<SeminarSlideItem> slideItems ← Bag #3
```

세 단계 모두 `List` + `FetchType.LAZY`로 선언되어 있고,
`@EntityGraph`가 이 세 Bag을 한 번에 JOIN fetch하려 했기 때문에 문제가 발생한다.

---

## 3. 해결 방법 비교

| 방법 | 장점 | 단점 |
|------|------|------|
| **단계별 쿼리** (채택) | 쿼리 명확, 카테시안 곱 없음 | 쿼리 수 증가 (4회) |
| `Set` 사용 | 간단한 수정 | 순서 보장 필요 시 별도 처리, `hashCode`/`equals` 필수 |
| `@BatchSize` | N+1 최소화 | Hibernate 내부 동작에 의존 |
| DTO Projection | 쿼리 최적화 | 복잡한 JPQL/QueryDSL 작성 필요 |

---

## 4. 채택한 해결 방법: 단계별 조회 (Step-by-step Query)

### 핵심 아이디어

하나의 거대한 JOIN 쿼리 대신, **4개의 집중된 쿼리**로 분리한다.

```
쿼리 1: Seminar 조회 (episodeId로)
쿼리 2: SeminarSection 목록 조회 (episodeId로)
쿼리 3: SeminarSlidePoint 목록 조회 (sectionIds IN 절)
쿼리 4: SeminarSlideItem 목록 조회 (slidePointIds IN 절)
```

각 쿼리는 단일 테이블을 대상으로 하며, 애플리케이션 레이어에서 `Map`으로 그루핑하여 계층 구조를 조립한다.

### 코드 변경 흐름

```
Before:
  SeminarJpaRepository
    └── @EntityGraph(sections + slidePoints + slideItems) ← 문제 지점
          └── SeminarRepositoryImpl.findByEpisodeId()
                └── EpisodeServiceImpl.buildSeminarResult()
                      └── SeminarEpisodeResult.from(seminar) ← 엔티티 그래프 순회

After:
  SeminarJpaRepository         ← Seminar만 단순 조회
  SeminarSectionJpaRepository  ← episodeId로 sections 조회
  SeminarSlidePointJpaRepository ← sectionIds로 slidePoints 조회
  SeminarSlideItemJpaRepository  ← slidePointIds로 slideItems 조회
        ↓
  SeminarRepositoryImpl        ← 위 4개 레포지토리 보유
        ↓
  EpisodeServiceImpl.buildSeminarResult()
    ├── seminarRepository.findByEpisodeId()
    ├── seminarRepository.findSectionsByEpisodeId()
    ├── seminarRepository.findSlidePointsBySectionIds()
    ├── seminarRepository.findSlideItemsBySlidePointIds()
    └── Map으로 그루핑 후 DTO 직접 조립
```

---

## 5. 수정된 코드

### `SeminarJpaRepository.java`

```java
// 수정 전: EntityGraph로 3단계 Bag 동시 fetch
@EntityGraph(attributePaths = {"sections", "sections.slidePoints", "sections.slidePoints.slideItems"})
@Query("SELECT s FROM Seminar s WHERE s.episodeId = :episodeId")
Optional<Seminar> findWithSectionsByEpisodeId(@Param("episodeId") UUID episodeId);

// 수정 후: episodeId가 @Id이므로 JpaRepository 기본 메서드(findById) 사용
// 커스텀 쿼리 제거
```

### `SeminarSectionJpaRepository.java`

```java
@Query("SELECT s FROM SeminarSection s WHERE s.seminar.episodeId = :episodeId ORDER BY s.displayOrder ASC")
List<SeminarSection> findBySeminarEpisodeId(@Param("episodeId") UUID episodeId);
```

### `SeminarSlidePointJpaRepository.java`

```java
@Query("SELECT sp FROM SeminarSlidePoint sp WHERE sp.section.id IN :sectionIds ORDER BY sp.displayOrder ASC")
List<SeminarSlidePoint> findBySectionIdIn(@Param("sectionIds") List<UUID> sectionIds);
```

### `SeminarSlideItemJpaRepository.java`

```java
@Query("SELECT si FROM SeminarSlideItem si WHERE si.slidePoint.id IN :slidePointIds ORDER BY si.displayOrder ASC")
List<SeminarSlideItem> findBySlidePointIdIn(@Param("slidePointIds") List<UUID> slidePointIds);
```

### `EpisodeServiceImpl.buildSeminarResult()`

```java
private SeminarEpisodeResult buildSeminarResult(Episode episode) {
    UUID episodeId = episode.getId();
    Seminar seminar = seminarRepository.findByEpisodeId(episodeId)
        .orElseThrow(() -> new BusinessException(EPISODE_NOT_FOUND));

    List<SeminarSection> sections = seminarRepository.findSectionsByEpisodeId(episodeId);

    List<UUID> sectionIds = sections.stream().map(SeminarSection::getId).toList();
    List<SeminarSlidePoint> slidePoints = sectionIds.isEmpty()
        ? List.of() : seminarRepository.findSlidePointsBySectionIds(sectionIds);

    List<UUID> slidePointIds = slidePoints.stream().map(SeminarSlidePoint::getId).toList();
    List<SeminarSlideItem> slideItems = slidePointIds.isEmpty()
        ? List.of() : seminarRepository.findSlideItemsBySlidePointIds(slidePointIds);

    Map<UUID, List<SeminarSlideItem>> itemsByPointId = slideItems.stream()
        .collect(Collectors.groupingBy(i -> i.getSlidePoint().getId()));

    Map<UUID, List<SeminarSlidePointResponse>> pointsBySectionId = slidePoints.stream()
        .collect(Collectors.groupingBy(
            sp -> sp.getSection().getId(),
            Collectors.mapping(
                sp -> SeminarSlidePointResponse.from(sp,
                    itemsByPointId.getOrDefault(sp.getId(), List.of()).stream()
                        .map(SeminarSlideItemResponse::from).toList()),
                Collectors.toList())));

    List<SeminarSectionResponse> sectionResponses = sections.stream()
        .map(s -> SeminarSectionResponse.from(s, pointsBySectionId.getOrDefault(s.getId(), List.of())))
        .toList();

    return new SeminarEpisodeResult(seminar.getEpisodeId(), seminar.getSeminarTitle(),
        seminar.getSummary(), sectionResponses);
}
```

---

## 6. 기존 패턴과의 일관성

`EpisodeServiceImpl` 내 다른 에피소드 타입(`PROLOGUE`, `STORY`, `QUIZ`)도 이미 동일한 단계별 조회 패턴을 따르고 있다.

```java
// PROLOGUE/STORY: 이미 단계별 조회 패턴 사용
List<EpisodeAsset> assets = episodeAssetRepository.findByEpisodeId(episode.getId());
List<UUID> assetIds = assets.stream().map(EpisodeAsset::getId).toList();
Map<UUID, List<Dialogue>> dialoguesByAsset = dialogueRepository
    .findByEpisodeAssetIdInOrderByOrderIndex(assetIds)
    .stream()
    .collect(Collectors.groupingBy(Dialogue::getEpisodeAssetId));
```

SEMINAR 타입도 이 패턴에 맞게 통일된다.

---

## 7. 성능 특성

| 항목 | 수정 전 | 수정 후 |
|------|---------|---------|
| SQL 쿼리 수 | 1회 (카테시안 곱 JOIN) | 4회 (단순 쿼리) |
| 결과 행 수 | `sections × points × items` (폭발적) | 각 테이블 실제 행 수 |
| 중복 행 | 발생 (Hibernate 역정규화 필요) | 없음 |
| N+1 문제 | 없음 | 없음 (IN 절로 일괄 조회) |
| 예외 가능성 | `MultipleBagFetchException` | 없음 |
