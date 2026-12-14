package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.designsystem.theme.LocalReduceMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType
import com.lucky_lotto.mvi_test.designsystem.theme.Pretendard

/**
 * 로또 공. 번호 구간 색 + 살짝 광택.
 * @param ring 넣은 번호 표시(흰 테 + 초록 테)
 * @param muted 맞지 않은 번호(QR 결과) — 회색 바탕 · 회색 글자
 */
@Composable
fun LottoBall(
    number: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    ring: Boolean = false,
    muted: Boolean = false,
) {
    val density = LocalDensity.current
    val fontSize = with(density) { (size * 0.42f).toSp() }
    val base = if (muted) LottoColor.GhostBall else LottoColor.ball(number)
    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                val r = this.size.minDimension / 2
                if (ring) {
                    drawCircle(LottoColor.Green, radius = r + 3.5.dp.toPx())
                    drawCircle(LottoColor.White, radius = r + 2.dp.toPx())
                }
                drawCircle(base, radius = r)
                if (!muted) {
                    drawCircle(
                        Brush.radialGradient(
                            0f to Color.White.copy(alpha = 0.6f),
                            0.26f to Color.White.copy(alpha = 0.12f),
                            0.44f to Color.Transparent,
                            center = Offset(this.size.width * 0.33f, this.size.height * 0.27f),
                            radius = this.size.width,
                        ),
                        radius = r,
                    )
                    drawCircle(
                        Brush.verticalGradient(0.72f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.10f)),
                        radius = r,
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = number.toString(),
            style = TextStyle(
                fontFamily = Pretendard,
                fontWeight = if (muted) FontWeight.Bold else FontWeight.ExtraBold,
                fontSize = fontSize,
                color = if (muted) LottoColor.Faint else Color.White,
                letterSpacing = with(density) { (-0.5).dp.toSp() },
                shadow = if (muted) null else Shadow(Color.Black.copy(alpha = 0.14f), Offset(0f, 1f), 1f),
            ),
        )
    }
}

/** 공이 나올 때: 작게 시작해 살짝 커졌다가 제 크기로(motion.md) */
@Composable
fun PopBall(number: Int, size: Dp, ring: Boolean = false, muted: Boolean = false) {
    val reduce = LocalReduceMotion.current
    val scale = remember { Animatable(if (reduce) 1f else 0.4f) }
    LaunchedEffect(number) {
        if (!reduce) scale.animateTo(1f, keyframes { durationMillis = 280; 1.12f at 196; 1f at 280 })
    }
    LottoBall(number, size, Modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value }, ring, muted)
}

/** 아직 안 나온 공 자리(점선 동그라미) */
@Composable
fun BallSlot(size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val w = 1.5.dp.toPx()
        drawCircle(
            LottoColor.SlotDash,
            radius = this.size.minDimension / 2 - w / 2,
            style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))),
        )
    }
}

/** 불러오는 중: 회색 빈 공이 은은하게 깜빡임(motion.md) */
@Composable
fun LoadingBall(size: Dp, modifier: Modifier = Modifier) {
    val reduce = LocalReduceMotion.current
    val alpha = if (reduce) 0.7f else {
        val t = rememberInfiniteTransition(label = "loading")
        t.animateFloat(0.45f, 0.9f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "a").value
    }
    Canvas(modifier.size(size)) { drawCircle(LottoColor.BarOff.copy(alpha = alpha)) }
}

/** 당첨 번호 6개 + 보너스 */
@Composable
fun WinningBalls(numbers: List<Int>, bonus: Int?, size: Dp, gap: Dp, modifier: Modifier = Modifier, plusColor: Color = LottoColor.Faint) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
        numbers.forEach { LottoBall(it, size) }
        if (bonus != null) {
            Text("+", style = LottoType.BodyBold, color = plusColor)
            LottoBall(bonus, size)
        }
    }
}

/** 불러오는 중인 당첨 번호 자리 */
@Composable
fun LoadingBalls(size: Dp, gap: Dp, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
        repeat(6) { LoadingBall(size) }
        Text("+", style = LottoType.BodyBold, color = LottoColor.Faint)
        LoadingBall(size)
    }
}
