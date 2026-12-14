package com.lucky_lotto.mvi_test.designsystem.component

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
