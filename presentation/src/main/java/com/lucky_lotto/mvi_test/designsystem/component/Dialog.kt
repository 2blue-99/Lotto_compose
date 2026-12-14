package com.lucky_lotto.mvi_test.designsystem.component

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.designsystem.theme.LocalReduceMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

data class DialogButton(val text: String, val tone: ButtonTone, val onClick: () -> Unit)

/**
 * 가운데 확인 창. 뒤가 서서히 어두워지고 창이 살짝 올라오며 나타난다(motion.md).
 * 화면 맨 위(가장 바깥 Box의 마지막)에 둔다.
 * @param onDismiss null 이면 바깥 · 뒤로가기로 닫히지 않는다(강제 업데이트)
 */
@Composable
fun LottoDialog(
    visible: Boolean,
    title: String,
    message: String?,
    buttons: List<DialogButton>,
    onDismiss: (() -> Unit)?,
    @DrawableRes icon: Int? = null,
    iconTint: androidx.compose.ui.graphics.Color = LottoColor.Green,
    center: Boolean = true,
    extra: (@Composable () -> Unit)? = null,
) {
    val reduce = LocalReduceMotion.current
    if (visible) BackHandler { onDismiss?.invoke() }
    AnimatedVisibility(visible, enter = fadeIn(tween(LottoMotion.FAST)), exit = fadeOut(tween(LottoMotion.FAST))) {
        Box(
            Modifier
                .fillMaxSize()
                .background(LottoColor.Scrim)
                .clickable(remember { MutableInteractionSource() }, null) { onDismiss?.invoke() }
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .animateEnterExit(enter = if (reduce) fadeIn() else slideInVertically(tween(LottoMotion.NORMAL)) { it / 12 } + fadeIn())
                    .clip(LottoRadius.Dialog)
                    .background(LottoColor.White)
                    .clickable(remember { MutableInteractionSource() }, null) { }
                    .padding(start = LottoSpace.XXXL, end = LottoSpace.XXXL, top = 28.dp, bottom = LottoSpace.XL),
                horizontalAlignment = if (center) Alignment.CenterHorizontally else Alignment.Start,
            ) {
                if (icon != null) {
                    Box(Modifier.size(60.dp).clip(LottoRadius.Box).background(LottoColor.GreenSoft), contentAlignment = Alignment.Center) {
                        Icon(painterResource(icon), null, Modifier.size(30.dp), tint = iconTint)
                    }
                    Spacer(Modifier.height(LottoSpace.ML))
                }
                Text(title, style = LottoType.TitleM, color = LottoColor.Ink, textAlign = if (center) TextAlign.Center else TextAlign.Start)
                if (message != null) {
                    Text(
                        message, style = LottoType.BodyL.copy(lineHeight = LottoType.BodyL.fontSize * 1.55f), color = LottoColor.Mute,
                        textAlign = if (center) TextAlign.Center else TextAlign.Start,
                        modifier = Modifier.padding(top = LottoSpace.SM),
                    )
                }
                extra?.invoke()
                Spacer(Modifier.height(LottoSpace.XXXL))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LottoSpace.S)) {
                    buttons.forEach { b ->
                        LottoButton(b.text, b.onClick, Modifier.weight(1f), tone = b.tone, height = LottoSize.Button + 2.dp, textStyle = LottoType.Headline, shape = LottoRadius.M)
                    }
                }
            }
        }
    }
}
