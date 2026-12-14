# 디자인

확정된 목업만 여기에 둔다. 원본 HTML은 저장소 루트 `mockups/`에 둔다.

- 🔜 2.0 색 · 디자인 시스템 목업 — 메인 색은 초록 계열([0007](../decisions/0007-main-color-green.md))
- 🚧 2.0 화면 목업
  - ✅ 홈 — [home.html](home.html) (원본 `mockups/06-home-v5.html`, 2026-12-13 확정)
    - 위: 연한 초록 바탕에 회차 티켓 카드. 옆으로 밀어 회차를 넘기고, 양옆 회차 카드가 살짝 보인다.
    - 가운데: 회색 버튼 세 칸(행운 추첨 · 통계 추첨 · 1등 지도).
    - 아래: 추첨 기록(로또 용지 모양). 「전체 보기」는 없다.
    - ⚠️ [0022](../decisions/0022-home-desk-and-torn-slip.md)로 바뀐 점: 아래쪽 바탕은 연회색, 버튼과 용지는 흰색, 용지는 위아래를 뜯어낸 모양 → [home-slip.html](home-slip.html)의 A안(원본 `mockups/28-home-slip-v1.html`, 2026-12-14 확정).
    - ⚠️ [0024](../decisions/0024-record-tags-and-year.md)로 바뀐 점: 고수 추첨 기록의 조건은 태그, 작년 기록은 연도 표시 → [record-cases.html](record-cases.html)(원본 `mockups/30-record-cases.html`).
    - ⚠️ [0026](../decisions/0026-bigger-home-card-and-clear-dock.md)로 바뀐 점: 회차 카드를 키움(고수 추첨 세 곳도 함께) → [home-card-and-gosu.html](home-card-and-gosu.html)(원본 `mockups/31-home-card-and-gosu.html`).
    - ⚠️ [0028](../decisions/0028-home-deep-green.md)로 바뀐 점: 위쪽이 진한 초록 → [home-green.html](home-green.html)의 A안(원본 `mockups/34-home-green-v1.html`).
    - 위로 올리면 회차 카드가 사라지고 「회차 + 작은 공」 한 줄만 남는다. 누르면 맨 위로 돌아간다.
  - ✅ 행운 추첨 — [lucky-draw.html](lucky-draw.html) (원본 `mockups/17-lucky-draw-v1.html`, 추첨기 움직임은 `mockups/05-drum-physics-v1.html`, 2026-12-13 확정)
    - ⚠️ [0027](../decisions/0027-lucky-note-and-warm-background.md)로 바뀐 점: 키워드 화면 → [lucky-mood.html](lucky-mood.html)의 A안(원본 `mockups/32-lucky-mood-v1.html`). 문구는 목업과 달리 「행운의 키워드를 넣어주세요」 한 줄.
    - 오른쪽 위 물음표와 「행운 추첨의 원리」 창 → [lucky-how.html](lucky-how.html)(원본 `mockups/43-lucky-how.html`, [0040](../decisions/0040-lucky-how.md)).
    - 추첨기 아래 큰 키워드 입력칸, 「최근」 칩(× 지움) · 「추천」 칩 5개. 추첨 중에는 입력칸 · 칩이 사라지고 [건너뛰기]만. 끝나면 확정한 결과 모양.
  - ✅ 고수 추첨(1.2의 통계 추첨) — [gosu-draw.html](gosu-draw.html) (원본 `mockups/13-gosu-draw-v6.html`, 2026-12-13 확정)
    - 한 페이지에서 끝낸다. 맨 위는 추첨기가 아니라 1~45번 나온 횟수 막대그래프(기간 3개월 · 6개월 · 1년 · 3년 · 전체([0034](../decisions/0034-period-all.md)), 기본 1년). 많이 나온 6개는 공 색으로 칠한다.
    - 그래프 아래에 많이 나온 6개를 번호 순서로 공과 횟수로 보여 준다. 공이나 막대를 누르면 「넣을 번호」가 된다.
    - 그 아래 옵션 상자: 번호 직접 고르기(처음엔 접힘, 넣을 번호 · 뺄 번호) · 홀짝 · 고저 · 총합(구간 4칸) · 번호 퍼짐(AC값) · 연속 번호. 홀짝 · 고저 · 총합 칸에는 역대 1등 비율을 붙인다.
    - 그래프 · 아래 공 · 번호판은 같은 넣을 번호를 쓴다. 어디서 눌러도 세 곳이 함께 바뀐다.
    - 아래 고정 판: 고른 옵션을 × 붙은 칩으로 줄바꿈해 모두 보여 준다(긴 칩은 「3:3 외 2」처럼 줄임). 맨 앞 둥근 화살표 = 전체 초기화. 그 아래 「추첨 시작」.
    - 추첨 시작: 맨 위로 올라가 막대가 한 번 출렁이고, 뽑힌 번호의 막대가 차례로 반짝인다.
  - ⚠️ [0016](../decisions/0016-simplify-before-dev.md)으로 바뀐 점(확정본 HTML에는 반영 안 됨): 결과 줄을 눌러 펼치는 기능 없음, 고수 추첨 홀짝 · 고저 · 총합은 하나만 고르고 「역대 %」 대신 「1등 최다」 하나만(`mockups/21-option-ratio-v1.html` C안), 「여러 개 선택」 글씨 없음.
  - ✅ 추첨 결과 — [result.html](result.html) (원본 `mockups/14-result-v1.html`, 2026-12-13 확정)
    - 추첨한 화면 안에 결과 용지(A~E). 큰 공 6개 + 총합 · 홀짝 · 고저 한 줄, 누르면 지표 9개.
    - 아래 [다시 추첨] [결과 저장](다섯 게임 한 번에), 오른쪽 위 복사 · 공유.
  - ✅ 추첨 기록 — [record.html](record.html) (원본 `mockups/16-record-v2.html`, 2026-12-13 확정)
    - 별도 화면 없음. 홈의 기록을 누르면 그 자리에서 다섯 게임 + [복사] [공유] [삭제]. 삭제는 확인 창. 비어 있으면 빈 용지 + 추첨 버튼 두 개.
  - ✅ 설정 — [settings.html](settings.html) (원본 `mockups/18-settings-v1.html`, 2026-12-13 확정)
    - 크림색 커피 상자([0036](../decisions/0036-settings-coffee-card.md), settings.html의 초록 상자를 대신함) + 「도움」 · 「앱 정보」 두 묶음, 한 줄 68px · 글자 18px. 후원 감사는 가운데 창.
  - ✅ 1등 판매점 지도 — [winner-map.html](winner-map.html) (원본 `mockups/19-winner-map-v1.html`, 2026-12-13 확정)
    - 큰 화살표로 회차 넘기기, 지도 핀 + 「N곳」 묶음, 판매점을 누르면 그곳으로 다가가고 [길찾기]. 지도 그림은 자리만 표시(실제로는 구글 지도).
    - ⚠️ [0035](../decisions/0035-map-fixed-and-free-gesture.md)로 바뀐 점: 지도는 고정하고 목록만 움직임, 회차 줄을 줄이고 누르면 회차 고르기 → [winner-map-v2.html](winner-map-v2.html)(원본 `mockups/39-winner-map-v2.html`).
  - ✅ QR 당첨 확인 · 업데이트 팝업 — [qr-update.html](qr-update.html) (원본 `mockups/22-qr-update-v1.html`, 2026-12-13 확정, B안)
    - QR 결과는 앱 안에서: 「N등 당첨!」, 당첨 번호, 맞은 공만 색 + 등수. 추첨 전 · 잘못된 QR · 카메라 거절 창. 강제(닫기 없음) · 권장([나중에]) 업데이트 팝업.
  - ✅ 움직임(애니메이션) 목록 — [motion.md](motion.md) (2026-12-13)
