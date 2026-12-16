# 행운 로또 추첨 문서

> **작업 전 이 페이지를 먼저 본다.** 규칙은 `requirements/`, 이유는 `decisions/`에서 찾는다. 규칙을 바꾸면 같은 커밋에서 문서도 고친다. 동작을 바꾸는 작업은 문서로 먼저 확정한 뒤 구현한다([0001](decisions/0001-docs-first.md)).

## 한 장 요약

**"번호를 뽑고, 그 번호가 어떤 모양인지 본다."** — 행운(키워드) 추첨 · 통계 추첨(2.0: 고수 추첨)으로 로또 번호 5게임을 뽑고, 기록 · 공유하고, 회차 당첨 번호를 보는 안드로이드 앱.

- **스토어**: 「행운로또 - 특별한 추첨」(2.0.0 배포 때 「행운 로또 추첨」에서 바꿈 — [0032](decisions/0032-store-name.md)) · 패키지 `com.lucky_lotto.mvi_test` · 개발자 블루코더 · 다운로드 100+.
- **현재 버전**: **2.1.1**(versionCode 14, 2026-12-16 출시) — 홈의 빈 기록 문구와 행운 추첨의 추천 키워드를 바꿈([0043](decisions/0043-home-empty-text-and-lucky-tags.md)).
- **이전 버전**: 2.1.0(versionCode 13, 2026-12-15 배포) · 2.0.0(versionCode 12, 2026-12-15 배포) · 1.2(versionCode 11, 2026-03-29 배포).
- **2.0.0에서 바꾼 것**: UI/UX 개편 + 분석 지표 중심([0004](decisions/0004-redesign-2-0-analysis-first.md) · 지표 9개 · 조건 7개 [0008](decisions/0008-analysis-indicators-and-conditions.md)). 1.2 문제는 모두 고쳤다([0009](decisions/0009-fix-1-2-issues-in-2-0.md), DB v1 → v2). 구매 연동은 넣지 않는다([0003](decisions/0003-no-purchase-link.md)).
- **데이터**: 추첨 기록 · 키워드는 기기 안(Room). 회차 당첨 번호는 동행복권 사이트에서 받는다. 서버 · 로그인 없음. Firebase는 이벤트 · Remote Config만(크래시 수집은 2.0에서 켬).

## 핵심 규칙

1. 한 번 추첨 = **5게임(A~E)**, 게임마다 1~45에서 서로 다른 번호 6개. → [draw](requirements/draw.md)
2. 키워드 추첨은 **같은 키워드라도 매번 다른 번호**. → [0005](decisions/0005-keyword-draw-random-each-time.md)
3. 지표는 **당첨 확률을 바꾸지 않는다.** 문구도 그렇게 읽히지 않게. → [analysis](requirements/analysis.md)
4. 앱에서 로또를 **사게 하지 않는다**(구매 화면 연결 · 번호 넘기기 포함). → [0003](decisions/0003-no-purchase-link.md)
5. 사용자가 입력한 **키워드 글자는 이벤트로 보내지 않는다.** → [0006](decisions/0006-firebase-like-client-manager.md)

## 지도

| 폴더 | 내용 | 언제 보나 |
|---|---|---|
| [requirements/](requirements/) | **현재 규칙**(주제별, 항목마다 ✅ 구현됨 / 🚧 작업 중 / 🔜 예정 / ⚠️ 1.2에 있는 문제) | 코드를 고치기 전 |
| [decisions/](decisions/README.md) | **결정 기록**(왜 이렇게 됐나, 뒤집힌 결정 포함) | "왜?"가 궁금할 때, 규칙을 바꿀 때 |
| [design/](design/README.md) | **확정 목업** — 원본 HTML은 저장소 루트 `mockups/` | UI 작업 전 |
| [changelog.md](changelog.md) | 사용자에게 보이는 변경 | 배포 노트 쓸 때 |

### requirements

| 문서 | 내용 |
|---|---|
| [draw.md](requirements/draw.md) | 키워드 추첨 · 통계 추첨 · 결과 · 저장 · 복사 · 공유 · 추첨 기록 화면 |
| [analysis.md](requirements/analysis.md) | 2.0 분석 지표 9개 · 조건 추첨 7개 · 역대 비율 |
| [rounds.md](requirements/rounds.md) | 당첨 번호 받기 · 홈 회차 카드 · 번호 통계 · DB |
| [screens.md](requirements/screens.md) | 화면 흐름 · QR 스캔 · 설정 · 1.2 디자인 값 |
| [ads-billing.md](requirements/ads-billing.md) | 앱 오픈 광고(10분 · 30%) · QR 전면 광고 · 커피 후원 |
| [operations.md](requirements/operations.md) | Firebase 이벤트 · 크래시 · Remote Config · 강제 업데이트 · 데이터 보안 표시 |

배포 절차 → [guides/release.md](guides/release.md). DB 마이그레이션 절차는 필요해지면 만든다.

## 지금 열려 있는 일

- ✅ 2026-12-14: `develop` 브랜치([0002](decisions/0002-develop-branch.md)) · 문서 틀 · 1.2 현재 기능 정리 · 결정 0001~0007.
- ✅ 2026-12-14: 2.0 범위 확정 — 결정 0008~0011(지표 · 조건, 1.2 문제 처리, 버전 · 배포 · git, 권장 업데이트 · 이벤트 값).
- 🔜 다음: 색 · 화면 목업 → 확정 → 2.0 이벤트 목록 → 구현.
- 남은 미정(목업 때 정함): 조건 설정 모양 · 총합 비율 구간 폭([analysis](requirements/analysis.md)) · 결과 · 기록 화면 모양([draw](requirements/draw.md)) · 회차 받기 실패 안내 · 한국 시간 고정([rounds](requirements/rounds.md)) · QR 안내 문구([screens](requirements/screens.md)) · 권장 업데이트 문구 · 개발 빌드 Crashlytics([operations](requirements/operations.md)).

### 1.2에 있는 문제(각 문서의 ⚠️) — 모두 2.0.0에서 고친다([0009](decisions/0009-fix-1-2-issues-in-2-0.md))

| 문제 | 사용자에게 보이는 결과 | 문서 |
|---|---|---|
| 홀짝을 3의 배수로 셈 | 홀짝 비율이 틀리게 나온다 | [draw](requirements/draw.md) |
| 통계 추첨에서 무작위 번호끼리 중복 검사 없음 | 한 게임에 같은 번호가 두 번 나올 수 있다 | [draw](requirements/draw.md) |
| 저장 · 복사 때 지금 입력값을 씀 | 기록의 키워드 · 포함 번호가 추첨 때와 다를 수 있다 | [draw](requirements/draw.md) |
| 강제 업데이트 버전 비교 오류 | 2.0 사용자에게 닫을 수 없는 업데이트 팝업이 뜰 수 있다(2.0 전에 꼭 고침) | [operations](requirements/operations.md) |
| 웹 주소가 아닌 QR을 열 때 예외 처리 없음 | 앱이 죽을 수 있다 | [screens](requirements/screens.md) |
| 회차 수를 줄 수로 판단, 회차 중복 방지 없음 | 같은 회차가 두 번 저장될 수 있다(확인 못 함) | [rounds](requirements/rounds.md) |
| 결제 대기 상태 미처리 | 대기 결제가 완료돼도 처리되지 않는다 | [ads-billing](requirements/ads-billing.md) |
| 기록 삭제에 확인 없음 · 요일 "토" 고정 · 당첨자 0명 회차 금액 빈칸 등 | 작은 화면 오류 | 각 문서 |
| ViewModel 작업 범위가 화면을 떠나도 취소되지 않음 | 화면에 여러 번 들어가면 같은 DB 감시가 쌓인다 | — (코드 구조, `presentation/.../base/BaseViewModel.kt`) |

## 버전 · 배포 · git

- 버전 이름은 세 자리, **2.0.0부터**(버그 수정 셋째 · 기능 추가 둘째 · 대규모 개편 첫째 자리). versionCode는 올릴 때마다 +1(1.2 = 11). → [0010](decisions/0010-version-release-git.md)
- 2.1.0까지는 Android Studio에서 서명해 손으로 올렸다. 2.1.1부터 태그를 푸시하면 GitHub가 서명해 Play Console에 초안으로 올린다 → [0044](decisions/0044-release-by-tag.md).
- `google-services.json` 세 파일은 다음 커밋에서 git 추적에서만 뺀다(로컬 파일 유지, 이력에는 남음). 루트 `PROJECT_STRUCTURE.md`는 지웠다(2026-12-14, 커밋된 적 없음).

## 기술 요약

Kotlin 2.0.0 · Jetpack Compose(Material3, BOM 2024.04.01) · MVI(Action · State · Effect) · Hilt · Navigation Compose · Room 2.7.0 · DataStore · Retrofit · CameraX + ML Kit(QR) · AdMob · Play Billing 8.3.0 · Firebase(Analytics · Remote Config) · minSdk 24 / target · compile 36 · Java 11 · AGP 8.9.1

```
presentation/   앱 · 화면(home · keyword · statistic · recode · qr · setting) · designsystem/common · 광고 · 결제 · 이벤트
domain/         모델 · Repository 인터페이스 · 타입(DrawType · RangeType)
data/           Room · DataStore · Retrofit(동행복권) · Remote Config · Repository 구현
```

방향: `presentation → domain ← data`(지금 `presentation`이 `data`도 직접 참조한다 — Hilt 연결용).
