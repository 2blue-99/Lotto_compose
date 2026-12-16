# 운영 — 이벤트 수집 · 크래시 수집 · Remote Config · 업데이트 안내

> 마지막 반영: 빈 기록 아래 버튼 없앰(0043) · 2026-12-16 / 종료 광고 10분(0042) · 2026-12-15 / 행운 추첨의 원리 창(0040) · 2026-12-14 / 평가 창(0038) · 2026-12-14 / 회차 받기 실패 이벤트(0037) · 2026-12-14 / 휴대폰 확인 뒤 고침(0019) · 2026-12-13 / 2.0.0 구현 반영 · 2026-12-13 / 2.0 이벤트 목록 확정(0018) · 2026-12-13 / 업데이트 팝업 문구(0017) · 2026-12-13 / 개발 빌드 Crashlytics 끔(0016) · 2026-12-13 / 권장 업데이트 · 이벤트 값 범위(0011) · 버전 규칙 · git 추적 해제(0010) · 버전 비교 수정(0009) · 2026-12-14 / 1.2(versionCode 11) 코드 기준으로 처음 작성 · 2026-12-14
> 표시: ✅ 구현됨 / 🚧 작업 중 / 🔜 예정 / ⚠️ 1.2에 있는 문제

2.0 방향 → [0006](../decisions/0006-firebase-like-client-manager.md)(거래처 관리 방식, 이벤트 이름 새로 정함, Crashlytics 켬).

## 1. Firebase 프로젝트

- ✅ 운영 `lucky-lotto-3ef62`(설정 파일 `presentation/src/release/google-services.json`) · 개발 `lucky-lotto-dev-ceed6`(`presentation/google-services.json`, 패키지 `com.lucky_lotto.mvi_test.dev`).
- ⚠️ `google-services.json`이 `.gitignore`에 있지만 세 파일(`presentation/` · `presentation/src/release/` · `presentation/release/`) 모두 git에 올라가 있다. → ✅ 다음 커밋에서 git 추적에서만 빼고 로컬 파일은 둔다([0010](../decisions/0010-version-release-git.md)).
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
- ✅ 2.0 이벤트 목록: 아래 「2-1. 2.0 이벤트」(확정, [0018](../decisions/0018-firebase-events-2-0.md)).
- ✅ 2.0 이벤트에 넣지 않는 것: 키워드 글자 · 뽑힌 번호 · 지표 값. 조건 추첨은 썼는지와 켠 조건의 종류(예: `odd_even`, `sum_range`)만 보낸다([0011](../decisions/0011-recommend-update-and-event-values.md)).

## 2-1. 2.0 이벤트 (✅ 확정 · 2026-12-13, [0018](../decisions/0018-firebase-events-2-0.md))

거래처 관리 방식([0006](../decisions/0006-firebase-like-client-manager.md)): 화면 진입은 `screen_view` 하나에 `screen_name`으로 구분하고(자동 화면 기록은 끔), 동작은 `화면_무엇_동작` 이름으로 보낸다. 이름은 `domain`의 한 파일에서만 정한다. 1.2 이름은 쓰지 않는다. **보내지 않는 것**: 키워드 글자, 뽑힌 번호, 지표 값, QR 안의 번호, 판매점 이름 · 주소(0011).

### 화면 진입 (`screen_view`의 `screen_name`)

| 이름 | 화면 |
|---|---|
| `home` | 홈 |
| `lucky_draw` | 행운 추첨 |
| `gosu_draw` | 고수 추첨 |
| `winner_map` | 1등 판매점 지도 |
| `qr_scan` · `qr_result` | QR 스캔 · QR 결과 |
| `settings` | 설정 |

### 동작

| 이벤트 | 언제 | 함께 보내는 값 |
|---|---|---|
| **홈** | | |
| `home_round_swipe` | 회차 카드를 옆으로 넘김(한 번 넘길 때마다) | |
| `home_round_list_open` · `home_round_select` | 회차 카드를 눌러 회차 목록을 엶 · 목록에서 고름 | |
| `home_mini_strip_click` | 위로 올렸을 때 생긴 「1254회 + 작은 공」 줄을 눌러 맨 위로 | |
| `home_lucky_click` · `home_gosu_click` · `home_map_click` | 가운데 타일 | `from`(tile) — 지도는 없음. 2.1.0까지는 빈 기록 아래 버튼에서 `empty`도 보냈다(0043) |
| `home_qr_click` · `home_settings_click` | 오른쪽 위 QR · 톱니 | |
| `record_expand` | 추첨 기록을 눌러 펼침(접을 때는 안 보냄) | `type`(lucky · gosu) |
| `record_copy` · `record_share` | 펼친 기록의 [복사] · [공유] | `type` |
| `record_delete_click` · `record_delete_cancel` · `record_delete` | [삭제] · 확인 창 [취소] · 지워짐 | `type` |
| **행운 추첨** | | |
| `lucky_drum_tap` | 추첨기를 손가락으로 누름(화면에 들어온 뒤 처음 한 번만) | |
| `lucky_recent_chip_click` · `lucky_recent_chip_delete` | 최근 칩 누름 · 칩의 × | |
| `lucky_suggest_chip_click` | 추천 칩 누름 | |
| `lucky_how_open` | 오른쪽 위 물음표를 눌러 「행운 추첨의 원리」를 엶(0040) | |
| `lucky_empty_keyword` | 빈칸으로 [추첨 시작] → 안내가 뜸 | |
| `lucky_draw_start` | 추첨 시작 | `keyword_from`(typed · recent · suggest) |
| **고수 추첨** | | |
| `gosu_period_select` | 막대그래프 기간 고름 | `period`(3m · 6m · 1y · 3y · all) |
| `gosu_pad_toggle` | 번호 직접 고르기 열고 닫음 | `open` |
| `gosu_number_select` | 넣을 · 뺄 번호를 켬(끌 때는 안 보냄) | `mode`(include · exclude) · `from`(top · pad. 그래프는 눌리지 않음 — 0019) |
| `gosu_condition_set` | 홀짝 · 고저 · 총합 · 번호 분포 · 연속 칩을 켬 | `condition`(odd_even · high_low · sum_range · ac_min · consecutive) · `is_top`(「1등 최다」 칩인지) |
| `gosu_condition_remove` | 아래 판 칩의 × | `condition`(위 다섯 + include · exclude) |
| `gosu_reset_click` | 아래 판 둥근 화살표(모두 끄기) | |
| `gosu_draw_start` | 추첨 시작 | `conditions`(켠 조건 종류를 쉼표로, 없으면 none) · `include_count` · `exclude_count` |
| `gosu_draw_impossible` | 뽑기 전에 불가능한 조합이라 안내함 | `conditions` |
| `gosu_draw_not_found` | 10,000번 안에 못 찾아 안내함 | `conditions` |
| **결과(행운 · 고수 공통)** | | |
| `draw_skip` | 추첨 중 [건너뛰기] | `type` |
| `result_save` | [결과 저장] → 저장됨 | `type` |
| `result_again_click` | [다시 추첨] | `type` |
| `result_copy` · `result_share` | 오른쪽 위 복사 · 공유 | `type` |
| **1등 지도** | | |
| `map_round_prev` · `map_round_next` | 회차 화살표 | |
| `map_round_list_open` · `map_round_select` | 회차 제목을 눌러 회차 목록을 엶 · 목록에서 고름 | |
| `map_cluster_click` | 「N곳」 동그라미 누름 | |
| `map_store_click` | 판매점을 누름 | `from`(pin · list) |
| `map_whole_click` | [전국 보기] | |
| `map_directions_click` | [길찾기] | |
| `map_load_fail` · `map_retry_click` | 판매점 자료를 받지 못함 · [다시 시도] | |
| **QR** | | |
| `qr_permission_result` | 카메라 허용 물음의 답 | `granted` |
| `qr_permission_settings_click` | 거절 안내 창 [설정 열기] | |
| `qr_scan_success` | 로또 용지 QR을 읽음 | |
| `qr_scan_invalid` | 로또 용지가 아닌 QR | |
| `qr_result_view` | 결과 화면이 보임 | `result`(win · lose · not_drawn) · `best_rank`(1~5, 낙첨 · 추첨 전은 0) |
| `qr_rescan_click` | [다시 스캔] | `from`(result · invalid) |
| **설정** | | |
| `settings_coffee_click` | [후원하기] | |
| `coffee_purchase` | 결제 결과 | `result`(success · cancel · error · pending) |
| `settings_review_click` · `settings_contact_click` · `settings_license_click` | 리뷰 · 문의 · 오픈소스 라이선스 | |
| **업데이트** | | |
| `update_popup_view` | 업데이트 팝업이 보임 | `kind`(forced · recommend) |
| `update_click` | [업데이트] | `kind` |
| `update_later_click` | 권장 팝업 [나중에] | |
| **광고** | | |
| `ad_show` | 광고가 실제로 화면에 보였을 때(1.2처럼 불러오기 시작할 때가 아님) | `ad_type`(app_open · interstitial) · `place`(lucky_draw · gosu_draw · qr) |
| `ad_fail` | 광고를 불러오지 못했거나 보여 주지 못함 | `ad_type` · `place` |
| **회차 받기** | | |
| `round_update_fail` | 인터넷이 되는데도 새 회차를 받지 못함([0037](../decisions/0037-round-update-safety.md)). 앱을 한 번 켠 동안 같은 이유는 한 번만 | `reason`(network = 연결 안 됨 · server = 서버 오류 · format = 응답 모양이 바뀜 · bad_value = 번호나 날짜가 이상함 · missing = 추첨 하루 뒤에도 회차가 없음) · `round`(못 받은 회차) |

## 3. 크래시 수집

- ⚠️ 없음. Crashlytics 플러그인이 주석으로 꺼져 있다(`presentation/build.gradle.kts`).
- ✅ 2.0: 운영 빌드에서만 켠다.

## 4. Remote Config

| 키 | 뜻 | 기본값 |
|---|---|---|
| ✅ `ad_show_probability` | 추첨 때 앱 오픈 광고를 보여 줄 확률(%) | 30 |
| ✅ `ad_cooldown_minutes` | 추첨 광고를 다시 안 보여 줄 시간(분). 종료 광고는 10분으로 고정(0042) | 10 |
| ✅ `forced_update_version` | 앱 버전이 이보다 낮으면 강제 업데이트 팝업 | 없음(빈 값) |
| ✅ `fetch_note` | 강제 업데이트 팝업 내용 | 없음(빈 값) |
| ✅ `recommend_update_version` | 앱 버전이 이보다 낮으면 권장 업데이트 팝업(2.0.0, [0011](../decisions/0011-recommend-update-and-event-values.md)) | 없음(빈 값) |

- ✅ 새 값을 받는 간격: 운영 5분, 개발 매번. 받기에 실패하면 지난 값으로 판단한다.
- ⚠️ 기본값 파일(`data/src/main/res/xml/remote_config_defaults.xml`)에는 `forced_update_version` · `fetch_note` 대신 쓰지 않는 키 `is_maintenance_mode` · `maintenance_message`가 들어 있다.

## 5. 강제 업데이트 팝업

- ✅ 2.0 문구([0017](../decisions/0017-qr-result-in-app.md), 화면 → [design/qr-update.html](../design/qr-update.html)): 강제 = 「새 버전으로 업데이트해 주세요」 + `fetch_note`(비면 「지금 버전에서는 앱을 쓸 수 없습니다. 업데이트 후 다시 열어 주세요.」) + [업데이트] 하나. 권장 = 「새 버전이 나왔습니다 / 더 편해진 새 버전을 써 보세요.」 + [나중에] [업데이트].

- ✅ 제목 "알림" · "업데이트가 필요해요." · 내용은 `fetch_note`, 비어 있으면 "더 나은 서비스를 위해 최신 버전으로 업데이트 해주세요." · [업데이트] → Play 스토어. 뒤로가기 · 바깥 누름으로 닫히지 않는다.
- ⚠️ **버전 비교가 틀렸다**(`data/.../util/Utils.kt` `isUpdateRequired`). 앞자리가 더 커도 뒷자리만 보고 판단한다. 예: 앱이 "2.0"이고 `forced_update_version`이 "1.5"면 2.0이 더 높은데도 0 < 5라서 **강제 업데이트 팝업이 뜬다.** 2.0을 내기 전에 반드시 고쳐야 한다(지금 Remote Config에 값이 있다면 2.0 사용자가 앱을 못 쓰게 된다). → ✅ 2.0.0: 자리별 숫자로 비교하고 앞자리가 크면 바로 "필요 없음", 빈 자리는 0(`1.2` = `1.2.0`, [0009](../decisions/0009-fix-1-2-issues-in-2-0.md) · [0010](../decisions/0010-version-release-git.md)).
- ✅ **권장 업데이트 팝업**(2.0.0, [0011](../decisions/0011-recommend-update-and-event-values.md)): 앱 버전 < `recommend_update_version`이면 닫을 수 있는 팝업을 **하루에 한 번** 띄운다. 강제가 권장보다 우선. 값이 비었거나 버전 모양이 아니면 띄우지 않는다. 문구는 위(0017).

## 5-1. 평가 창(Google Play 인앱 리뷰)

- ✅ 2.0: 행운 · 고수 추첨을 합쳐 10번 끝낸 뒤 추첨 화면에서 홈으로 돌아오면 Play에 평가 창을 한 번 요청한다([0038](../decisions/0038-in-app-review.md)). 띄울지는 Play가 정한다. 업데이트 팝업이 떠 있으면 요청하지 않는다.

## 6. 스토어 데이터 보안 표시

- ⚠️ Play 스토어에는 "수집된 데이터가 없습니다"로 표시돼 있다(2026-12-13 확인). 1.2도 Firebase Analytics로 앱 사용 기록을 보내고 있어, 표시와 실제가 맞지 않을 수 있다. 2.0에서 Crashlytics까지 켜면 데이터 보안 양식을 고쳐야 한다.

## 미정

1. (정함) 2.0 이벤트 목록 → 2-1절, [0018](../decisions/0018-firebase-events-2-0.md).
2. (정함) 개발 빌드는 Crashlytics를 끄고 운영 빌드에서만 켠다 → [0016](../decisions/0016-simplify-before-dev.md).
