# 운영 — 이벤트 수집 · 크래시 수집 · Remote Config · 업데이트 안내

> 마지막 반영: 권장 업데이트 · 이벤트 값 범위(0011) · 버전 규칙 · git 추적 해제(0010) · 버전 비교 수정(0009) · 2026-12-14 / 1.2(versionCode 11) 코드 기준으로 처음 작성 · 2026-12-14
> 표시: ✅ 구현됨 / 🚧 작업 중 / 🔜 예정 / ⚠️ 1.2에 있는 문제

2.0 방향 → [0006](../decisions/0006-firebase-like-client-manager.md)(거래처 관리 방식, 이벤트 이름 새로 정함, Crashlytics 켬).

## 1. Firebase 프로젝트

- ✅ 운영 `lucky-lotto-3ef62`(설정 파일 `presentation/src/release/google-services.json`) · 개발 `lucky-lotto-dev-ceed6`(`presentation/google-services.json`, 패키지 `com.lucky_lotto.mvi_test.dev`).
- ⚠️ `google-services.json`이 `.gitignore`에 있지만 세 파일(`presentation/` · `presentation/src/release/` · `presentation/release/`) 모두 git에 올라가 있다. → 🔜 다음 커밋에서 git 추적에서만 빼고 로컬 파일은 둔다([0010](../decisions/0010-version-release-git.md)).
- ⚠️ Firebase BOM 버전이 모듈마다 다르다(presentation 34.0.0 · data 33.0.0).

## 2. 이벤트 수집(1.2)

- ✅ `presentation/.../util/AppEvent.kt`. 모든 이벤트에 `event_category`(screen · click · ad)를 붙인다.

| 이벤트 | 언제 |
|---|---|
| `screen_home` · `screen_keyword` · `screen_statistic` · `screen_record` · `screen_setting` · `screen_qr` | 화면 진입 |
| `recommend_keyword_button` · `recommend_statistic_button` | [추첨하기] |
| `click_title_expand_keyword` · `click_title_expand_statistic` | 설명 상자 누름 |
| `click_recent_keyword_chip` · `click_suggest_keyword_chip` | 최근 · 추천 칩 |
| `click_statistic_range_select` · `click_statistic_number_select` | 기간 탭 · 번호 고름(고를 때만) |
| `click_save_button` · `click_copy_button` · `click_share_button` | 추첨 결과의 저장 · 복사 · 공유(기록 화면의 복사 · 공유는 안 셈) |
| `ad_opening_shown` · `ad_front_video_shown` | 광고 |

- ⚠️ `ad_opening_shown`은 광고를 보여 줄 때가 아니라 **불러오기 시작할 때** 기록된다. `ad_front_video_shown`은 광고가 없어 실패해도 기록된다.
- ⚠️ 설정 · 홈 버튼 · QR 결과 · 기록 화면 동작은 기록하지 않는다.
- 🔜 2.0 이벤트 목록: 화면 목업이 정해진 뒤 이 절에 표로 확정한다.
- 🔜 2.0 이벤트에 넣지 않는 것: 키워드 글자 · 뽑힌 번호 · 지표 값. 조건 추첨은 썼는지와 켠 조건의 종류(예: `odd_even`, `sum_range`)만 보낸다([0011](../decisions/0011-recommend-update-and-event-values.md)).

## 3. 크래시 수집

- ⚠️ 없음. Crashlytics 플러그인이 주석으로 꺼져 있다(`presentation/build.gradle.kts`).
- 🔜 2.0: 운영 빌드에서만 켠다.

## 4. Remote Config

| 키 | 뜻 | 기본값 |
|---|---|---|
| ✅ `ad_show_probability` | 추첨 때 앱 오픈 광고를 보여 줄 확률(%) | 30 |
| ✅ `ad_cooldown_minutes` | 광고를 보여 준 뒤 다시 안 보여 줄 시간(분) | 10 |
| ✅ `forced_update_version` | 앱 버전이 이보다 낮으면 강제 업데이트 팝업 | 없음(빈 값) |
| ✅ `fetch_note` | 강제 업데이트 팝업 내용 | 없음(빈 값) |
| 🔜 `recommend_update_version` | 앱 버전이 이보다 낮으면 권장 업데이트 팝업(2.0.0, [0011](../decisions/0011-recommend-update-and-event-values.md)) | 없음(빈 값) |

- ✅ 새 값을 받는 간격: 운영 5분, 개발 매번. 받기에 실패하면 지난 값으로 판단한다.
- ⚠️ 기본값 파일(`data/src/main/res/xml/remote_config_defaults.xml`)에는 `forced_update_version` · `fetch_note` 대신 쓰지 않는 키 `is_maintenance_mode` · `maintenance_message`가 들어 있다.

## 5. 강제 업데이트 팝업

- ✅ 제목 "알림" · "업데이트가 필요해요." · 내용은 `fetch_note`, 비어 있으면 "더 나은 서비스를 위해 최신 버전으로 업데이트 해주세요." · [업데이트] → Play 스토어. 뒤로가기 · 바깥 누름으로 닫히지 않는다.
- ⚠️ **버전 비교가 틀렸다**(`data/.../util/Utils.kt` `isUpdateRequired`). 앞자리가 더 커도 뒷자리만 보고 판단한다. 예: 앱이 "2.0"이고 `forced_update_version`이 "1.5"면 2.0이 더 높은데도 0 < 5라서 **강제 업데이트 팝업이 뜬다.** 2.0을 내기 전에 반드시 고쳐야 한다(지금 Remote Config에 값이 있다면 2.0 사용자가 앱을 못 쓰게 된다). → 🔜 2.0.0: 자리별 숫자로 비교하고 앞자리가 크면 바로 "필요 없음", 빈 자리는 0(`1.2` = `1.2.0`, [0009](../decisions/0009-fix-1-2-issues-in-2-0.md) · [0010](../decisions/0010-version-release-git.md)).
- 🔜 **권장 업데이트 팝업**(2.0.0, [0011](../decisions/0011-recommend-update-and-event-values.md)): 앱 버전 < `recommend_update_version`이면 닫을 수 있는 팝업을 **하루에 한 번** 띄운다. 강제가 권장보다 우선. 값이 비었거나 버전 모양이 아니면 띄우지 않는다. 문구는 목업 때.

## 6. 스토어 데이터 보안 표시

- ⚠️ Play 스토어에는 "수집된 데이터가 없습니다"로 표시돼 있다(2026-12-13 확인). 1.2도 Firebase Analytics로 앱 사용 기록을 보내고 있어, 표시와 실제가 맞지 않을 수 있다. 2.0에서 Crashlytics까지 켜면 데이터 보안 양식을 고쳐야 한다.

## 미정

1. 2.0 이벤트 목록(화면 목업 확정 뒤).
2. 개발용 Firebase 프로젝트(`lucky-lotto-dev-ceed6`)에 Crashlytics도 켤지 — 거래처 관리는 개발 빌드에서 끈다.
