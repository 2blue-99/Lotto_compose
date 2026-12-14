package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

fun Modifier.lineBorder(shape: Shape, color: Color = LottoColor.Line, width: androidx.compose.ui.unit.Dp = 1.dp) =
    this.border(width, color, shape)

/**
 * 위 제목줄: 뒤로 · 제목 · 오른쪽 아이콘. 상태 표시줄만큼 아래로 내린다.
 */
@Composable
fun LottoTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = Color.Transparent,
    contentColor: Color = LottoColor.Ink,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier
            .fillMaxWidth()
            .background(background)
            .statusBarsPadding()
            .height(LottoSize.TopBar)
            .padding(start = LottoSpace.S, end = LottoSpace.XS),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LottoIconButton(R.drawable.ic_back, "뒤로", onBack, tint = contentColor)
        Text(
            title, style = LottoType.TitleS, color = contentColor, modifier = Modifier.weight(1f),
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        actions()
    }
}

/** 흰 상자(고수 추첨 옵션 · 그래프) */
@Composable
fun SectionBox(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(LottoRadius.Box)
            .background(LottoColor.White)
            .padding(horizontal = LottoSpace.L, vertical = LottoSpace.XL),
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = LottoSpace.ML), verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = LottoType.Headline, color = LottoColor.Ink, modifier = Modifier.weight(1f))
            if (trailing != null) Text(trailing, style = LottoType.Caption, color = LottoColor.Mute)
        }
        content()
    }
}

/**
 * 화면 아래 고정 판의 바탕: 위 모서리 둥금 · 얇은 윗선 · 위로 퍼지는 그림자(0026).
 * 안드로이드 기본 그림자는 아래쪽으로 져서 위쪽이 거의 안 보이므로 직접 그린다.
 */
fun Modifier.panelSurface(): Modifier = this
    .drawBehind {
        val corner = CornerRadius(24.dp.toPx())
        val layers = 18
        for (i in layers downTo 1) {
            // 판에 가까울수록 진하게 겹친다
            val near = 1f - (i - 1f) / layers
            drawRoundRect(LottoColor.PanelShadow.copy(alpha = 0.022f * near), Offset(0f, -i.dp.toPx()), size, corner)
        }
        drawRoundRect(LottoColor.PanelLine, Offset(0f, -1.dp.toPx()), size, corner)
    }
    .clip(LottoRadius.Panel)
    .background(LottoColor.White)

/** 화면 아래 고정 판(흰 바탕 · 위 모서리 둥금 · 그림자) */
@Composable
fun BottomPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .panelSurface()
            .navigationBarsPadding()
            .padding(start = LottoSpace.L, end = LottoSpace.L, top = LottoSpace.M, bottom = LottoSpace.XXXL),
        content = content,
    )
}

/** 설정 묶음 제목 */
@Composable
fun GroupLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, style = LottoType.Label, color = LottoColor.Mute, modifier = modifier.padding(start = LottoSpace.S, top = LottoSpace.XXXL, bottom = LottoSpace.ML))
}

/** 칩 묶음 위 작은 제목(행운 추첨 「최근」 · 「추천」) */
@Composable
fun ChipGroupLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text, style = LottoType.Label.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold), color = LottoColor.Mute,
        modifier = modifier.padding(start = LottoSpace.XXS, top = LottoSpace.XL, bottom = 9.dp),
    )
}

/** 회색 작은 꼬리표(자동 · 수동) */
@Composable
fun SoftTag(text: String, modifier: Modifier = Modifier, strong: Boolean = false) {
    Box(
        modifier
            .height(26.dp)
            .clip(if (strong) LottoRadius.Pill else LottoRadius.XS)
            .background(if (strong) LottoColor.Green else LottoColor.Paper)
            .padding(horizontal = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = LottoType.CaptionBold, color = if (strong) LottoColor.White else LottoColor.Mute)
    }
}
