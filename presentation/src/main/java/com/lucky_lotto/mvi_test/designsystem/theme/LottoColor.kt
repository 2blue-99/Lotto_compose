package com.lucky_lotto.mvi_test.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * 2.0 색 토큰(0007 초록 계열, 확정 목업 docs/design 의 html 의 값).
 * 화면 코드에는 색 값을 직접 쓰지 않고 이 이름만 쓴다.
 */
object LottoColor {
    // 초록
    val Green = Color(0xFF1E9E62)
    val GreenDeep = Color(0xFF147A4A)
    val GreenSoft = Color(0xFFEAF6EF)
    val GreenLine = Color(0xFFCFE8DA)
    /** 홈 위쪽 진한 초록 바탕. Bar 는 제목줄 아래 이어지는 한 줄(0028) */
    val HomeTop = Color(0xFF0F6E3F)
    val HomeMiddle = Color(0xFF178A51)
    val HomeBottom = Color(0xFF1E9E62)
    val HomeBar = Color(0xFF137B47)
    /** 회차 카드 뒤의 은은한 빛 */
    val HomeGlow = Color(0xFF96F0BE)
    val StageTop = Color(0xFFE6F4EC)
    val StageBottom = Color(0xFFEFF8F3)
    val MintTop = Color(0xFFDDF3E6)
    /** 설정 커피 상자의 크림색 */
    val CoffeeTop = Color(0xFFFFF5E0)
    val CoffeeBottom = Color(0xFFFCE6BF)
    val CoffeeShadow = Color(0x8C78551E)
    val DotOff = Color(0xFFC3D9CC)

    // 글자 · 바탕
    val Ink = Color(0xFF171C1A)
    val Ink2 = Color(0xFF3E4743)
    val Mute = Color(0xFF717B76)
    val Faint = Color(0xFFA9B1AD)
    val Hair = Color(0xFFECEFED)
    val Paper = Color(0xFFF3F5F4)
    /** 홈 아래쪽 바탕. 흰 버튼과 흰 용지가 놓인다(0022) */
    val Desk = Color(0xFFEAEEEC)
    val White = Color(0xFFFFFFFF)
    val Line = Color(0xFFE3E7E5)
    val Disabled = Color(0xFFCFD5D2)
    val Pressed = Color(0xFFF6F8F7)
    val Arrow = Color(0xFFB8BFBB)

    // 용지(결과 · 기록)
    val Slip = Color(0xFFFDFDFB)
    val SlipBorder = Color(0xFFE8E8E1)
    val SlipDash = Color(0xFFDEDED7)
    val SlipLetter = Color(0xFFA3AAA6)
    val SlipText = Color(0xFF2A302D)
    val SlotDash = Color(0xFFCDD2D7)

    // 경고
    val Danger = Color(0xFFE5484D)
    val DangerText = Color(0xFFD64545)

    // 덮개 · 알림
    val Scrim = Color(0x730A140F)
    val Toast = Color(0xEB171C1A)
    val GreenShadow = Color(0x8C145A37)
    /** 화면 아래 고정 판의 윗선 · 위로 퍼지는 그림자(0026) */
    val PanelLine = Color(0xFFD5DDD9)
    val PanelShadow = Color(0xFF102E20)

    // 그래프
    val BarOff = Color(0xFFDCE2DF)
    val BarExcluded = Color(0xFFF1F3F2)
    val Axis = Color(0xFFE3E8E5)

    // 추첨기
    /** 통 테두리와 받침(0027) */
    val DrumLine = Color(0xFF4DB383)
    val DrumInner = Color(0xFFF4F8F6)
    val DrumEdge = Color(0xFFE9EFEC)
    val DrumNumber = Color(0x61191F28)

    // 행운 추첨에서 키워드를 넣는 화면(0027)
    val MoodTop = Color(0xFFDDF1E5)
    val MoodMiddle = Color(0xFFF1F8EE)
    val MoodWarm = Color(0xFFFFFAEC)
    val MoodBottom = Color(0xFFFFF7E6)
    val MoodLeaf = Color(0xFF58B685)
    val Note = Color(0xFFFFFEF8)
    val NoteTape = Color(0xBF9ED3B4)
    val NoteDash = Color(0xFFD9DFC9)

    // QR 카메라
    val Camera = Color(0xFF111111)
    val CameraCenter = Color(0xFF2A2F2C)
    val ScanLine = Color(0xFF3DDC84)
    val GhostBall = Color(0xFFEEF0EF)

    // 지도
    val MapWater = Color(0xFFDCEBF3)

    /** 로또 공 색(1~10 노랑 · 11~20 파랑 · 21~30 빨강 · 31~40 회색 · 41~45 연두) */
    fun ball(number: Int): Color = when (number) {
        in 1..10 -> Color(0xFFF7B500)
        in 11..20 -> Color(0xFF4FB6E8)
        in 21..30 -> Color(0xFFF7615E)
        in 31..40 -> Color(0xFFA3A8AD)
        else -> Color(0xFF9ECB2E)
    }

    /** 추첨기 안의 연한 공 색 */
    fun ballLight(number: Int): Color = when (number) {
        in 1..10 -> Color(0xFFFDE9A6)
        in 11..20 -> Color(0xFFCDEBF8)
        in 21..30 -> Color(0xFFFFD3D3)
        in 31..40 -> Color(0xFFE2E2E2)
        else -> Color(0xFFE3F1B8)
    }
}
