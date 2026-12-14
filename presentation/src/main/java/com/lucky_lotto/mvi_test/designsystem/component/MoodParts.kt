package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.designsystem.theme.LocalReduceMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import kotlin.math.PI
import kotlin.math.sin

/** 연두에서 크림색으로 이어지는 바탕(0027) */
fun Modifier.moodBackground(): Modifier = background(
    Brush.verticalGradient(0f to LottoColor.MoodTop, 0.4f to LottoColor.MoodMiddle, 0.74f to LottoColor.MoodWarm, 1f to LottoColor.MoodBottom),
)

/** 떠다니는 잎 하나. [x] 는 폭의 비율, [y] 와 [size] 는 dp, [phase] 는 흔들림이 시작하는 자리(0~1) */
private class Leaf(val x: Float, val y: Float, val size: Float, val alpha: Float, val phase: Float)

private val Leaves = listOf(
    Leaf(0.115f, 47f, 26f, 0.50f, 0.1f),
    Leaf(0.880f, 29f, 18f, 0.42f, 0.4f),
    Leaf(0.880f, 164f, 34f, 0.36f, 0.7f),
    Leaf(0.083f, 188f, 20f, 0.42f, 0.3f),
    Leaf(0.203f, 128f, 15f, 0.30f, 0.6f),
)

/** 잎 한 장(48칸 기준). 네 번 돌려 네잎클로버가 된다 */
private const val LEAF = "M24,23C16,19 13,12 17,8c3,-3 6,-1 7,2 1,-3 4,-5 7,-2 4,4 1,11 -7,15z"

/** 지금 자리를 가운데로 48칸 크기의 네잎클로버를 그린다 */
private fun DrawScope.clover(path: Path, color: Color, alpha: Float) = translate(-24f, -24f) {
    repeat(4) { rotate(90f * it, Offset(24f, 24f)) { drawPath(path, color, alpha) } }
}

/** 추첨기 둘레에 천천히 떠다니는 네잎클로버. 움직임 줄이기를 켠 휴대폰에서는 멈춰 있다(0027) */
@Composable
fun FloatingClovers(modifier: Modifier = Modifier) {
    val path = remember { PathParser().parsePathString(LEAF).toPath() }
    val time = if (LocalReduceMotion.current) null else rememberInfiniteTransition(label = "clover")
        .animateFloat(0f, 1f, infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Restart), label = "clover")
    Canvas(modifier) {
        Leaves.forEach { leaf ->
            // -1 ~ 1 을 부드럽게 오간다
            val sway = sin(((time?.value ?: 0f) + leaf.phase) * 2 * PI).toFloat()
            val center = Offset(size.width * leaf.x + 5.dp.toPx() * sway, (leaf.y + 8f * sway).dp.toPx())
            translate(center.x, center.y) {
                rotate(12f * sway, Offset.Zero) {
                    scale(leaf.size.dp.toPx() / 48f, Offset.Zero) {
                        clover(path, LottoColor.MoodLeaf, leaf.alpha)
                    }
                }
            }
        }
    }
}

/** 홈 바탕에 비치는 클로버 하나. [x] 는 폭의 비율, [y] 는 초록 바탕 맨 아래에서 위로 잰 dp */
private class StageClover(val x: Float, val y: Float, val size: Float, val alpha: Float, val angle: Float)

private val StageClovers = listOf(
    StageClover(0.917f, 310f, 118f, 0.11f, 18f),
    StageClover(0.073f, 75f, 128f, 0.10f, -14f),
    StageClover(0.470f, 292f, 34f, 0.16f, 30f),
    StageClover(0.634f, 44f, 22f, 0.16f, 10f),
)

/**
 * 홈 위쪽의 진한 초록 바탕과 은은한 클로버(0028). 제목줄과 회차 카드 자리가 한 장의 바탕을 나눠 그려 이어져 보인다.
 * @param total 바탕 전체 높이(px)
 * @param top 이 부분이 전체에서 시작하는 높이(px)
 * @param decoAlpha 아래로 내리면 두 부분이 어긋나므로 클로버와 카드 뒤의 빛을 0으로 감춘다
 */
@Composable
fun Modifier.homeStage(total: () -> Float, top: () -> Float, decoAlpha: () -> Float): Modifier {
    val path = remember { PathParser().parsePathString(LEAF).toPath() }
    return drawBehind {
        val height = total().coerceAtLeast(1f)
        val start = -top()
        drawRect(
            Brush.verticalGradient(
                0f to LottoColor.HomeTop, 0.55f to LottoColor.HomeMiddle, 1f to LottoColor.HomeBottom,
                startY = start, endY = start + height,
            ),
        )
        val fade = decoAlpha()
        if (fade > 0f) clipRect {
            // 회차 카드 뒤에서 퍼지는 옆으로 긴 빛
            val center = Offset(size.width / 2, start + height * 0.57f)
            val radius = size.width * 0.61f
            scale(1f, 0.76f, center) {
                drawCircle(
                    Brush.radialGradient(
                        0f to LottoColor.HomeGlow.copy(alpha = 0.50f * fade), 0.6f to LottoColor.HomeGlow.copy(alpha = 0.16f * fade), 1f to LottoColor.HomeGlow.copy(alpha = 0f),
                        center = center, radius = radius,
                    ),
                    radius, center,
                )
            }
            StageClovers.forEach { c ->
                translate(size.width * c.x, start + height - c.y.dp.toPx()) {
                    rotate(c.angle, Offset.Zero) {
                        scale(c.size.dp.toPx() / 48f, Offset.Zero) { clover(path, Color.White, c.alpha * fade) }
                    }
                }
            }
        }
    }
}
