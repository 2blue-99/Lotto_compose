package com.lucky_lotto.mvi_test.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** 간격 토큰 */
object LottoSpace {
    val XXS = 4.dp
    val XS = 6.dp
    val S = 8.dp
    val SM = 10.dp
    val M = 12.dp
    val ML = 14.dp
    val L = 16.dp
    val XL = 18.dp
    val XXL = 20.dp
    val XXXL = 22.dp
    val Huge = 28.dp
}

/** 크기 토큰 */
object LottoSize {
    val TopBar = 52.dp
    val IconButton = 44.dp
    val Icon = 23.dp
    val Cta = 62.dp
    val CtaSub = 118.dp
    val Button = 56.dp
    val ActionButton = 44.dp
    val SettingRow = 68.dp
    /** 기록 용지 머리 한 줄(그림 · 태그 · 날짜) */
    val RecordHead = 28.dp
    val ChipTall = 58.dp
    val Chip = 48.dp
    val KeywordChip = 36.dp
    /** 키워드를 적는 쪽지(0027) */
    val Note = 76.dp
    val BallResult = 36.dp
    val BallCard = 30.dp
    /** 홈 회차 카드의 공. 화면이 좁으면 카드 폭에 맞춰 이보다 작아진다(0026) */
    val BallHome = 36.dp
    val BallMini = 26.dp
    val BallTop = 40.dp
    val BallPad = 30.dp
    val BallQr = 34.dp
    val Drum = 196.dp
    val Tile = 108.dp
    /** 1등 지도 높이(0035) */
    val Map = 340.dp
    /** 1등 지도에서 회차를 넘기는 화살표 버튼(0035) */
    val RoundArrow = 46.dp
    /** 위쪽 줄 물음표 원 · 설명 창의 순서 원(0040) */
    val HelpCircle = 34.dp
    val StepCircle = 32.dp
}

/** 모서리 토큰 */
object LottoRadius {
    val Slip = RoundedCornerShape(4.dp)
    val XS = RoundedCornerShape(7.dp)
    val S = RoundedCornerShape(12.dp)
    val M = RoundedCornerShape(14.dp)
    val L = RoundedCornerShape(16.dp)
    val XL = RoundedCornerShape(18.dp)
    val Box = RoundedCornerShape(20.dp)
    val Dialog = RoundedCornerShape(22.dp)
    val Panel = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val Sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val Pill = RoundedCornerShape(50)
}

/**
 * 움직임 토큰(docs/design/motion.md). 0.2~0.4초, 같은 종류는 같은 시간 · 곡선.
 */
object LottoMotion {
    const val FAST = 200
    const val NORMAL = 300
    const val SLOW = 400
    const val MAP = 600
    /** 화면이 바뀔 때 움직이기 전에 기다리는 시간(0031) */
    const val SCREEN_DELAY = 150
    /** 행운 · 고수 추첨이 끝나고 맨 아래로 내려가는 시간(0033) */
    const val RESULT_SCROLL = 600
    /** 앱을 켤 때 홈 회차 카드가 최신 회차까지 미끄러지는 시간(1.2와 같음, 0030) */
    const val ROUND_INTRO = 500
    /** 결과 줄이 차례로 나오는 간격 */
    const val ROW_STAGGER = 300L
    val Standard: Easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
    /** 천천히 출발해 천천히 멈춘다. 회차 카드가 미끄러질 때 쓴다(0030) */
    val Gentle: Easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
}
