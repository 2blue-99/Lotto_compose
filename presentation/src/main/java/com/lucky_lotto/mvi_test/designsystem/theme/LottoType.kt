package com.lucky_lotto.mvi_test.designsystem.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.lucky_lotto.mvi_test.R

val Pretendard = FontFamily(
    Font(R.font.pretendard_regular, FontWeight.Normal),
    Font(R.font.pretendard_medium, FontWeight.Medium),
    Font(R.font.pretendard_semi_bold, FontWeight.SemiBold),
    Font(R.font.pretendard_bold, FontWeight.Bold),
    Font(R.font.pretendard_extra_bold, FontWeight.ExtraBold),
)

private fun style(size: Float, weight: FontWeight, spacing: TextUnit = (-0.25).sp) = TextStyle(
    fontFamily = Pretendard,
    fontSize = size.sp,
    fontWeight = weight,
    letterSpacing = spacing,
    lineHeight = 1.4.em,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
)

/**
 * 글자 토큰. 나이 드신 분이 읽기 쉽게 본문은 16sp 이상을 쓴다.
 */
object LottoType {
    /** 홈 카드 회차 "1254회" */
    val Display = style(32f, FontWeight.ExtraBold, (-1.4).sp)
    /** QR 결과 「2등 당첨!」 */
    val Hero = style(30f, FontWeight.ExtraBold, (-1).sp)
    /** 지도 회차 */
    val TitleL = style(24f, FontWeight.ExtraBold, (-0.6).sp)
    /** 확인 창 제목 */
    val TitleM = style(21f, FontWeight.Bold, (-0.5).sp)
    /** 위 제목줄 · 큰 버튼 */
    val TitleS = style(19f, FontWeight.Bold, (-0.5).sp)
    /** 묶음 제목("추첨 기록" · 상자 제목) */
    val Headline = style(18f, FontWeight.Bold, (-0.5).sp)
    /** 설정 한 줄 · 판매점 이름 */
    val BodyStrong = style(18f, FontWeight.SemiBold, (-0.4).sp)
    val BodyL = style(16.5f, FontWeight.Normal)
    val BodyLBold = style(16.5f, FontWeight.Bold)
    val Body = style(16f, FontWeight.Normal)
    val BodyBold = style(16f, FontWeight.SemiBold)
    val BodyS = style(15.5f, FontWeight.Normal)
    val BodySBold = style(15.5f, FontWeight.SemiBold)
    val Label = style(14.5f, FontWeight.Bold)
    val Caption = style(13.5f, FontWeight.Normal)
    val CaptionBold = style(13.5f, FontWeight.Bold)
    val Small = style(12f, FontWeight.SemiBold)
    val Micro = style(11f, FontWeight.Normal)
    /** 기록 용지의 번호 줄 "03 11 19 24 32 40" */
    val Mono = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 17.sp, letterSpacing = 0.7.sp)
}
