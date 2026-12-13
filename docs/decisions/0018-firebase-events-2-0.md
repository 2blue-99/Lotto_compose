---
status: 채택
date: 2026-12-13
---
# 0018. 2.0 Firebase 이벤트 목록 확정

## 맥락

[0006](0006-firebase-like-client-manager.md)에서 거래처 관리 방식을 따르고 이벤트 이름은 2.0에서 새로 정하기로 했다. [0011](0011-recommend-update-and-event-values.md)에서 번호 · 지표 값은 보내지 않기로 했다. 2026-12-13 화면 목업이 모두 확정된 뒤 Claude가 초안을 만들고 주인님이 그대로 확정했다. 이벤트 이름은 한번 올라가면 바꾸기 어렵다(이전 자료와 끊긴다).

## 결정

1. 목록은 [requirements/operations.md](../requirements/operations.md) 2-1절의 표 그대로다. 화면 진입 `screen_view` + `screen_name` 7개(`home` · `lucky_draw` · `gosu_draw` · `winner_map` · `qr_scan` · `qr_result` · `settings`), 동작은 `화면_무엇_동작` 이름 약 55개.
2. QR 결과에는 가장 높은 등수(`best_rank`, 1~5, 없으면 0)와 결과 종류(`result`)만 보낸다. 번호는 보내지 않는다.
3. 광고는 실제로 화면에 보였을 때만 `ad_show`, 못 보여 주면 `ad_fail`(1.2의 잘못 세는 문제를 고침).
4. 추첨기 누름(`lucky_drum_tap`)은 화면에 들어올 때마다 처음 한 번만 보낸다.
5. 보내지 않는 것: 키워드 글자, 뽑힌 번호, 지표 값, QR 안의 번호, 판매점 이름 · 주소.
6. 이름은 `domain`의 한 파일에서만 정하고, 동작을 더하거나 바꾸면 2-1절 표도 같은 커밋에서 고친다.

## 고려한 대안

- 1.2 이름(`screen_home`, `click_save_button` 등)을 이어 쓰기 — 0006에서 새로 정하기로 했다.

## 결과

- 좋은 점: 화면마다 무엇을 얼마나 쓰는지, 고수 추첨에서 어떤 조건을 많이 쓰는지 알 수 있다.
- 감수할 점: 1.2 자료와 이름이 이어지지 않는다. Play 스토어 데이터 보안 양식을 고쳐야 한다(operations.md 6절).

## 관련

- [requirements/operations.md](../requirements/operations.md) 2-1절
