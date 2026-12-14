package com.lucky_lotto.mvi_test.designsystem.component

import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Column
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

/** 큰 글자 입력칸 + 오른쪽 지우기 단추 */
@Composable
fun LottoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onDone: () -> Unit = {},
    label: String? = null,
) {
    var focused by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth()) {
        if (label != null) Text(label, style = LottoType.BodyBold, color = LottoColor.Ink2, modifier = Modifier.padding(start = 4.dp, bottom = LottoSpace.S))
        FieldBox(value, onValueChange, placeholder, onDone, focused) { focused = it }
    }
}

@Composable
private fun FieldBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onDone: () -> Unit,
    focused: Boolean,
    onFocus: (Boolean) -> Unit,
) {
    val style = LottoType.TitleS.copy(fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = LottoColor.Ink)
    Row(
        Modifier.fillMaxWidth().reportTypingArea(focused).height(LottoSize.Field).clip(LottoRadius.L).background(LottoColor.Paper).padding(start = 18.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) Text(placeholder, style = style.copy(fontWeight = FontWeight.Medium), color = LottoColor.Faint, maxLines = 1)
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = style,
                cursorBrush = SolidColor(LottoColor.Green),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                modifier = Modifier.fillMaxWidth().onFocusChanged { onFocus(it.isFocused) },
            )
        }
        AnimatedVisibility(value.isNotEmpty(), enter = fadeIn(tween(LottoMotion.FAST)), exit = fadeOut(tween(LottoMotion.FAST))) {
            Box(Modifier.size(44.dp).clip(LottoRadius.Pill).pressable { onValueChange("") }, contentAlignment = Alignment.Center) {
                Box(Modifier.size(26.dp).clip(LottoRadius.Pill).background(LottoColor.Disabled), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_close), "입력 지우기", Modifier.size(13.dp), tint = LottoColor.White)
                }
            }
        }
    }
}
