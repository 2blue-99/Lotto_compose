package com.lucky_lotto.mvi_test.designsystem.component

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

/** 이 화면에 있는 동안만 휴대폰 맨 위 시계 · 배터리를 흰색으로 한다. 떠나면 원래의 검은색으로 돌린다(0028) */
@Composable
fun LightStatusBarIcons() {
    val window = LocalActivity.current?.window ?: return
    LifecycleResumeEffect(window) {
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        bars.isAppearanceLightStatusBars = false
        onPauseOrDispose { bars.isAppearanceLightStatusBars = true }
    }
}
