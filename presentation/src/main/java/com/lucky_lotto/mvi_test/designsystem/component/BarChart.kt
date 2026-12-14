package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType
import kotlin.math.sin

/**
 * 1~45번이 기간 동안 나온 횟수 막대그래프(고수 추첨 맨 위).
 * @param waveSeconds 추첨 시작 뒤 물결 출렁임 경과 시간(초). null 이면 멈춤
 */
@Composable
fun NumberBarChart(
    counts: List<Int>,
    barColor: (Int) -> Color,
    showDot: (Int) -> Boolean,
    modifier: Modifier = Modifier,
    waveSeconds: Float? = null,
    /** 이 값이 바뀌면(기간 바꿈) 막대가 바닥에서 다시 자란다 */
    growKey: Any? = null,
) {
    val max = (counts.maxOrNull() ?: 0).coerceAtLeast(1)
    val grow = remember { Animatable(0f) }
    LaunchedEffect(growKey) {
        grow.snapTo(0f)
        grow.animateTo(1f, tween(LottoMotion.SLOW + LottoMotion.FAST, easing = LottoMotion.Standard))
    }
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(88.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Bottom) {
            for (i in 0 until 45) {
                val n = i + 1
                val color by animateColorAsState(barColor(n), tween(LottoMotion.NORMAL), label = "bar")
                val wave = waveSeconds?.let { e -> if (e < 1.1f) 1f + 0.45f * sin(e * 14f - i * 0.38f) * (1f - e / 1.1f) else 1f } ?: 1f
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics { contentDescription = "${n}번 ${counts.getOrElse(i) { 0 }}번 나옴" },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Box(Modifier.size(5.dp).clip(CircleShape).background(if (showDot(n)) LottoColor.Green else Color.Transparent))
                    Spacer(Modifier.height(3.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height((6 + counts.getOrElse(i) { 0 } / max.toFloat() * 74).dp)
                            .graphicsLayer { scaleY = wave * grow.value; transformOrigin = TransformOrigin(0.5f, 1f) }
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp, bottomStart = 1.dp, bottomEnd = 1.dp))
                            .background(color),
                    )
                }
            }
        }
        HorizontalDivider(color = LottoColor.Axis, thickness = 1.dp)
        Row(Modifier.fillMaxWidth().padding(top = 5.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            for (i in 0 until 45) {
                val n = i + 1
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    if (n == 1 || n % 10 == 0 || n == 45) {
                        Text(n.toString(), style = LottoType.Micro, color = LottoColor.Faint, softWrap = false, modifier = Modifier.wrapContentWidth(unbounded = true))
                    }
                }
            }
        }
    }
}
