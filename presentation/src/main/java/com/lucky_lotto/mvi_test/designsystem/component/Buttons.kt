package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateDpAsState
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

enum class ButtonTone { Primary, Sub, Done, Soft, Outline, Danger }

private fun toneColors(tone: ButtonTone): Pair<Color, Color> = when (tone) {
    ButtonTone.Primary -> LottoColor.Green to LottoColor.White
    ButtonTone.Sub -> LottoColor.Paper to LottoColor.Ink2
    ButtonTone.Done -> LottoColor.GreenSoft to LottoColor.GreenDeep
    ButtonTone.Soft -> LottoColor.GreenSoft to LottoColor.GreenDeep
    ButtonTone.Outline -> LottoColor.White to LottoColor.Ink
    ButtonTone.Danger -> LottoColor.Danger to LottoColor.White
}

/**
 * 큰 버튼(추첨 시작 · 결과 저장 · 다시 추첨 등).
 */
@Composable
fun LottoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: ButtonTone = ButtonTone.Primary,
    height: Dp = LottoSize.Cta,
    textStyle: TextStyle = LottoType.TitleS,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true,
    shape: androidx.compose.ui.graphics.Shape = LottoRadius.XL,
    textColor: Color? = null,
    /** 화면 아래 큰 실행 단추처럼 떠 보여야 할 때. 못 누를 때는 그림자를 없앤다 */
    elevated: Boolean = false,
) {
    val (bg0, fg1) = toneColors(tone)
    // 못 누르는 단추는 회색으로 보여 준다
    val bg = if (enabled) bg0 else LottoColor.Disabled
    val fg = if (enabled) textColor ?: fg1 else LottoColor.White
    val lift by animateDpAsState(if (elevated && enabled) 12.dp else 0.dp, tween(LottoMotion.NORMAL), label = "lift")
    Box(
        modifier = modifier
            .height(height)
            .shadow(lift, shape, ambientColor = LottoColor.GreenShadow, spotColor = LottoColor.GreenShadow)
            .clip(shape)
            .background(bg)
            .then(if (tone == ButtonTone.Outline) Modifier.lineBorder(shape) else Modifier)
            .pressable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = text to icon,
            transitionSpec = { fadeIn(tween(LottoMotion.NORMAL)) togetherWith fadeOut(tween(LottoMotion.NORMAL)) },
            label = "button",
        ) { (t, i) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LottoSpace.XS)) {
                if (i != null) Icon(painterResource(i), null, Modifier.size(20.dp), tint = fg)
                Text(t, style = textStyle, color = fg)
            }
        }
    }
}

/** 제목줄 · 상자 안의 아이콘 버튼(44dp) */
@Composable
fun LottoIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LottoColor.Ink,
    iconSize: Dp = LottoSize.Icon,
) {
    Box(
        modifier
            .size(LottoSize.IconButton)
            .clip(LottoRadius.Pill)
            .pressable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription, Modifier.size(iconSize), tint = tint)
    }
}

/** 둥근 작은 버튼(초기화 · 회차 화살표) */
@Composable
fun RoundIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    enabled: Boolean = true,
    shape: androidx.compose.ui.graphics.Shape = LottoRadius.Pill,
) {
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(LottoColor.Paper)
            .pressable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(icon), contentDescription, Modifier.size(size * 0.48f),
            tint = if (enabled) LottoColor.Ink2 else LottoColor.Disabled,
        )
    }
}

/** 아래 판의 [다시 추첨] [결과 저장] */
@Composable
fun ResultButtons(saved: Boolean, onAgain: () -> Unit, onSave: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(LottoSpace.SM)) {
        LottoButton("다시 추첨", onAgain, Modifier.width(LottoSize.CtaSub), tone = ButtonTone.Sub)
        LottoButton(
            text = if (saved) "저장했습니다" else "결과 저장",
            onClick = onSave,
            modifier = Modifier.weight(1f),
            tone = if (saved) ButtonTone.Done else ButtonTone.Primary,
            icon = if (saved) R.drawable.ic_check else null,
        )
    }
}
