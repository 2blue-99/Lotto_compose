---
status: 채택
date: 2026-12-14
---
# 0039. Play 스토어의 2026년 기준에 맞춰 targetSdk를 36, 결제 라이브러리를 8로 올린다

## 맥락

2026년 8월 31일부터 업데이트를 올리려면 targetSdk가 36 이상이고 Play Billing Library가 8 이상이어야 한다. 연장 신청 기한(11월 1일)도 지났다. 앱은 35와 7.1.1이라 2.0.0을 올릴 수 없었다.

## 결정

1. compileSdk와 targetSdk를 36으로 올린다. 안드로이드 16을 지원하는 빌드 도구가 필요해 AGP는 8.9.1, Gradle은 8.13으로 올린다.
2. 결제 라이브러리는 8.3.0으로 올린다. 2027년 8월 31일까지 쓸 수 있다. 코틀린을 올리지 않아도 되도록, 앱이 쓰지 않는 `billing-ktx` 대신 `billing`을 쓴다.
3. 화면은 지금처럼 세로로만 쓴다. targetSdk 36부터 큰 화면(태블릿 · 펼친 폴더블)에서는 세로 고정이 풀리므로, 매니페스트에 세로 고정을 유지하는 설정을 넣는다. 이 설정은 targetSdk 37부터 듣지 않으므로 그때 가로 화면을 정한다.

## 고려한 대안

- 결제 라이브러리 9: 2028년 8월까지 쓸 수 있지만 바뀌는 것이 더 많아 이번에는 고르지 않았다.

## 관련

- [targetSdk 기준](https://developer.android.com/google/play/requirements/target-sdk) · [결제 라이브러리 기한](https://developer.android.com/google/play/billing/deprecation-faq) · [안드로이드 16에서 달라지는 것](https://developer.android.com/about/versions/16/behavior-changes-16)
