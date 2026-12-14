package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import kotlin.math.roundToInt

/** 위아래 가장자리를 뜯어낸 종이 모양(0022). 반달 홈이 양끝까지 딱 맞게 들어가도록 간격을 조금씩 조절한다 */
private object TornPaperShape : Shape {
    private val STEP = 12.dp
    private val NOTCH = 4.dp

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = with(density) { NOTCH.toPx() }
        val count = (size.width / with(density) { STEP.toPx() }).roundToInt().coerceAtLeast(1)
        val step = size.width / count
        val path = Path().apply {
            moveTo(0f, 0f)
            for (i in 0 until count) {
                val cx = (i + 0.5f) * step
                arcTo(Rect(cx - r, -r, cx + r, r), 180f, -180f, forceMoveTo = false)
            }
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            for (i in count - 1 downTo 0) {
                val cx = (i + 0.5f) * step
                arcTo(Rect(cx - r, size.height - r, cx + r, size.height + r), 0f, -180f, forceMoveTo = false)
            }
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

/** 책상 위에 놓인 뜯어낸 용지: 그림자 + 종이색 */
fun Modifier.tornPaper(): Modifier = this
    .shadow(6.dp, TornPaperShape, clip = false, ambientColor = LottoColor.GreenShadow, spotColor = LottoColor.GreenShadow)
    .clip(TornPaperShape)
    .background(LottoColor.Slip)
