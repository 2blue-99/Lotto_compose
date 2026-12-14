package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace

/**
 * 화면 아래에 떠 있는 판(버튼 · 조건 칩)의 실제 높이.
 * 스크롤 내용 끝에 이만큼 빈칸을 두어, 맨 아래까지 내리면 마지막 상자가 판에 가리지 않게 한다.
 */
@Stable
class DockSpace {
    var heightPx by mutableIntStateOf(0)
        internal set
}

@Composable
fun rememberDockSpace(): DockSpace = remember { DockSpace() }

/** 아래 판에 붙여 높이를 잰다 */
fun Modifier.measureDock(space: DockSpace): Modifier = onSizeChanged { space.heightPx = it.height }

/** 스크롤 내용 맨 끝에 두는 빈칸(아래 판 높이 + 조금) */
@Composable
fun DockSpacer(space: DockSpace) {
    val density = LocalDensity.current
    Spacer(Modifier.height(with(density) { space.heightPx.toDp() } + LottoSpace.M))
}

/** 입력칸을 누르면 키보드 위에 뜬 아래 판에도 가리지 않게 화면을 올린다(0027) */
@Composable
fun Modifier.keepAboveDock(focused: Boolean, space: DockSpace): Modifier {
    val requester = remember { BringIntoViewRequester() }
    var size by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val keyboard = WindowInsets.ime.getBottom(density)
    LaunchedEffect(focused, keyboard) {
        if (!focused || keyboard == 0) return@LaunchedEffect
        // 키보드가 올라오는 동안에는 높이가 계속 바뀐다. 다 올라온 뒤 한 번만 움직인다
        delay(80)
        val below = space.heightPx + with(density) { LottoSpace.L.toPx() }
        requester.bringIntoView(Rect(0f, 0f, size.width.toFloat(), size.height + below))
    }
    return bringIntoViewRequester(requester).onSizeChanged { size = it }
}
