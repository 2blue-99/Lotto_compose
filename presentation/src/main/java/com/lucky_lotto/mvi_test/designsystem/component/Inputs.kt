package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

/** 테이프로 붙인 쪽지 모양 입력칸. 쪽지 어디를 눌러도 적을 수 있고, 적으면 오른쪽에 지우기 단추가 나온다(0027) */
@Composable
fun NoteField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    dock: DockSpace,
    modifier: Modifier = Modifier,
    onDone: () -> Unit = {},
) {
    var focused by remember { mutableStateOf(false) }
    val style = LottoType.TitleM.copy(color = LottoColor.Ink, textAlign = TextAlign.Center)
    Box(
        modifier
            .fillMaxWidth()
            .reportTypingArea(focused)
            .keepAboveDock(focused, dock)
            .height(LottoSize.Note)
            .shadow(8.dp, LottoRadius.Slip, ambientColor = LottoColor.GreenShadow, spotColor = LottoColor.GreenShadow)
            .background(LottoColor.Note)
            .drawBehind {
                val y = size.height - 15.dp.toPx()
                val side = 26.dp.toPx()
                drawLine(
                    LottoColor.NoteDash, Offset(side, y), Offset(size.width - side, y), 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())),
                )
            },
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = style,
            cursorBrush = SolidColor(LottoColor.Green),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier.fillMaxSize().onFocusChanged { focused = it.isFocused },
        ) { field ->
            Box(Modifier.fillMaxSize().padding(horizontal = 46.dp), contentAlignment = Alignment.Center) {
                if (value.isEmpty() && !focused) Text(placeholder, style = LottoType.TitleS.copy(fontWeight = FontWeight.Medium), color = LottoColor.Faint, maxLines = 1)
                field()
            }
        }
        AnimatedVisibility(
            value.isNotEmpty(), Modifier.align(Alignment.CenterEnd),
            enter = fadeIn(tween(LottoMotion.FAST)), exit = fadeOut(tween(LottoMotion.FAST)),
        ) {
            Box(Modifier.size(LottoSize.IconButton).clip(LottoRadius.Pill).pressable { onValueChange("") }, contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_close), "입력 지우기", Modifier.size(16.dp), tint = LottoColor.Mute)
            }
        }
    }
}

/** 쪽지 위에 걸쳐 붙는 테이프. [NoteField] 와 같은 Box 안 맨 위 가운데에 겹쳐 놓는다 */
@Composable
fun NoteTape(modifier: Modifier = Modifier) {
    Box(modifier.offset(y = (-10).dp).rotate(-2f).size(78.dp, 21.dp).background(LottoColor.NoteTape))
}
