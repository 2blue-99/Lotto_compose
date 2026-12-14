package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.designsystem.theme.LocalReduceMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

/** QR 네모 안내(흰 모서리 + 위아래로 움직이는 초록 줄) */
@Composable
fun ScanFrame(modifier: Modifier = Modifier) {
    val reduce = LocalReduceMotion.current
    val t = if (reduce) 0.5f else rememberInfiniteTransition(label = "scan").animateFloat(0f, 1f, infiniteRepeatable(tween(2000), RepeatMode.Reverse), label = "y").value
    Canvas(modifier.size(240.dp)) {
        val w = 5.dp.toPx(); val len = 44.dp.toPx(); val r = 14.dp.toPx(); val s = size.width
        fun corner(x: Float, y: Float, dx: Float, dy: Float) {
            val p = Path().apply {
                moveTo(x, y + dy * len); lineTo(x, y + dy * r)
                quadraticTo(x, y, x + dx * r, y); lineTo(x + dx * len, y)
            }
            drawPath(p, Color.White, style = Stroke(w, cap = StrokeCap.Round))
        }
        val h = w / 2
        corner(h, h, 1f, 1f); corner(s - h, h, -1f, 1f); corner(h, s - h, 1f, -1f); corner(s - h, s - h, -1f, -1f)
        val y = 18.dp.toPx() + (200.dp.toPx()) * t
        drawRoundRect(LottoColor.ScanLine, Offset(16.dp.toPx(), y), Size(s - 32.dp.toPx(), 3.dp.toPx()), CornerRadius(2.dp.toPx()))
    }
}

/** QR 결과 맨 위(「2등 당첨!」 · 「낙첨」 · 「아직 추첨 전입니다」) */
@Composable
fun QrResultHead(caption: String, title: String, detail: String, highlight: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(LottoRadius.Dialog)
            .background(if (highlight) Brush.linearGradient(listOf(LottoColor.CoffeeTop, LottoColor.StageTop)) else Brush.linearGradient(listOf(LottoColor.Paper, LottoColor.Paper)))
            .padding(horizontal = LottoSpace.XXL, vertical = LottoSpace.XXXL),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(caption, style = LottoType.Body.copy(fontSize = LottoType.BodyS.fontSize * 0.97f), color = LottoColor.Mute)
        Text(title, style = if (highlight) LottoType.Hero else LottoType.Hero.copy(fontSize = LottoType.Hero.fontSize * 0.87f), color = if (highlight) LottoColor.GreenDeep else LottoColor.Ink, modifier = Modifier.padding(vertical = 6.dp), textAlign = TextAlign.Center)
        Text(detail, style = LottoType.Body, color = LottoColor.Ink2, textAlign = TextAlign.Center)
    }
}

/** QR 결과 한 게임: 맞은 공만 색, 오른쪽 등수 */
@Composable
fun TicketRankRow(letter: String, numbers: List<Int>, hit: (Int) -> Boolean, rankText: String?, win: Boolean, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = LottoSpace.M), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LottoSpace.SM)) {
        Text(letter, style = LottoType.BodyBold, color = LottoColor.SlipLetter, modifier = Modifier.width(14.dp))
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            numbers.forEach { n -> LottoBall(n, LottoSize.BallQr, muted = !hit(n)) }
        }
        if (rankText != null) {
            Text(rankText, style = if (win) LottoType.BodyLBold else LottoType.Body, color = if (win) LottoColor.GreenDeep else LottoColor.Faint, modifier = Modifier.width(44.dp), textAlign = TextAlign.End)
        }
    }
}

/** 흰 테두리 상자 */
@Composable
fun OutlineBox(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxWidth().clip(LottoRadius.XL).background(LottoColor.White).lineBorder(LottoRadius.XL).padding(horizontal = LottoSpace.L, vertical = LottoSpace.ML)) { content() }
}

/** 광고 전 3초 숫자(줄어드는 원) */
@Composable
fun CountdownCircle(seconds: Int, progress: Float, modifier: Modifier = Modifier) {
    Box(modifier.size(64.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(64.dp)) {
            val w = 5.dp.toPx()
            drawArc(LottoColor.GreenSoft, 0f, 360f, false, topLeft = Offset(w / 2, w / 2), size = Size(size.width - w, size.height - w), style = Stroke(w))
            drawArc(LottoColor.Green, -90f, 360f * progress, false, topLeft = Offset(w / 2, w / 2), size = Size(size.width - w, size.height - w), style = Stroke(w, cap = StrokeCap.Round))
        }
        Text("$seconds", style = LottoType.TitleL, color = LottoColor.GreenDeep)
    }
}

/** 카메라 화면 위 검은 틀 + 안내 글씨 */
@Composable
fun ScanOverlay(modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        ScanFrame()
        Text(
            "복권 용지의 QR 코드를\n네모 안에 맞춰 주세요",
            style = LottoType.TitleS, color = LottoColor.White, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = LottoSpace.XXXL),
        )
    }
}
