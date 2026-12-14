package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned

/** 지금 글자를 받고 있는 입력칸이 화면 어디에 있는지 기억한다 */
class TypingArea {
    internal var bounds: Rect? = null
}

val LocalTypingArea = staticCompositionLocalOf { TypingArea() }

/**
 * 앱 맨 바깥에 붙인다. 입력칸 밖을 누르면 입력칸에서 빠져나와 키보드가 내려간다.
 * 다른 단추 · 칩을 누를 때도 그 단추는 그대로 눌린다(누름을 가로채지 않는다).
 */
fun Modifier.dismissKeyboardOnOutsideTap(area: TypingArea, focus: FocusManager): Modifier =
    pointerInput(area, focus) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val box = area.bounds
            if (box != null && !box.contains(down.position)) focus.clearFocus()
        }
    }

/** 입력칸에 붙여 자기 자리를 알린다 */
@Composable
internal fun Modifier.reportTypingArea(focused: Boolean): Modifier {
    val area = LocalTypingArea.current
    if (!focused) area.bounds = null
    return onGloballyPositioned { if (focused) area.bounds = it.boundsInRoot() }
}
