---
status: 채택
date: 2026-12-14
---
# 0006. Firebase(이벤트 · 크래시 수집)는 거래처 관리 앱 방식을 따르고, 이벤트 이름을 새로 정한다

## 맥락

1.2는 `presentation/.../util/AppEvent.kt` 한 파일에 이벤트 20여 개를 두고 여기저기서 직접 보낸다. Crashlytics는 의존성만 있고 플러그인이 주석으로 꺼져 있다(`presentation/build.gradle.kts`). 2.0에서 이벤트를 골고루 넣기로 했다.

참고한 두 앱:
- 거래처 관리: 모듈 `data` · `domain` · `presentation` 3개. 이름은 domain의 `CmAnalytics.kt` 한 곳(`CmScreen` · `CmEvent` · `CmParam`). 인터페이스 `AnalyticsRepository`(domain) → 구현(data) → UseCase. 화면은 `LocalAnalytics`, ViewModel은 주입.
- 내돈지켜: 모듈이 `core:*` · `feature:*`로 잘게 나뉘어 있고, `core:analytics` 모듈과 다이얼로그 자동 기록까지 있다.

## 결정

- **거래처 관리 방식을 따른다.** 이 앱도 모듈이 `data` · `domain` · `presentation` 3개라 구조가 같다(주인님 제안, Claude 동의).
- 화면 진입과 버튼 · 팝업 동작을 골고루 기록한다. 화면 진입은 `screen_view` 하나로 보내고 `screen_name`으로 구분한다. Firebase 자동 화면 기록은 끈다(두 번 세지 않게).
- **이벤트 이름은 새로 정한다.** 1.2의 `screen_home` · `click_save_button` 같은 이름은 2.0에서 쓰지 않는다.
- **Crashlytics를 켠다.** 운영 빌드에서만 수집한다.
- **보내지 않는 것: 사용자가 입력한 키워드 글자.** 번호 · 지표 값을 보낼지는 이벤트 목록을 정할 때 함께 정한다.
- 이벤트 목록은 [requirements/operations.md](../requirements/operations.md)에서 확정한다.

## 고려한 대안

- 내돈지켜 방식 — 다이얼로그 자동 기록 등 편한 점이 있지만, 모듈 구조가 달라 그대로 옮기기 어렵다.
- 1.2 이벤트 이름 유지 — Firebase에서 1.2와 2.0 데이터가 이어지지만, 이름 규칙이 섞여 있고 이벤트 수가 적어 잃는 것이 적다.

## 결과

- 좋은 점: 앱이 죽는 원인과 쓰이는 기능을 알 수 있다. 다른 앱과 같은 방식이라 관리가 쉽다.
- 감수할 점: Firebase에서 1.2 이벤트와 2.0 이벤트가 이어지지 않는다. 스토어 데이터 보안 양식에 크래시 기록 수집을 적어야 한다(지금 스토어 표시는 "수집된 데이터가 없습니다").

## 관련

- 거래처 관리 `docs/requirements/operations.md` · `docs/decisions/0022-firebase-crash-events-update-review.md`
- 개발용 Firebase 프로젝트는 이미 있다(`lucky-lotto-dev-ceed6`). 개발 빌드에서도 Crashlytics를 켤지는 미정 → [operations.md 미정](../requirements/operations.md#미정)
