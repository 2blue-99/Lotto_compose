package com.lucky_lotto.mvi_test.designsystem.component

import android.os.SystemClock
import android.view.ViewTreeObserver
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView

private const val MAX_HOLD_MS = 1_000L

/**
 * [waiting]인 동안 화면을 그리지 않는다. 앱을 켤 때 쓰면 그동안 스플래시가 그대로 보인다(0030).
 * 오래 걸려도 1초가 지나면 그린다.
 */
@Composable
fun HoldFirstFrame(waiting: Boolean) {
    val view = LocalView.current
    if (!waiting) return
    DisposableEffect(view) {
        val start = SystemClock.uptimeMillis()
        val listener = ViewTreeObserver.OnPreDrawListener {
            val draw = SystemClock.uptimeMillis() - start > MAX_HOLD_MS
            if (!draw) view.postInvalidateOnAnimation()
            draw
        }
        view.viewTreeObserver.addOnPreDrawListener(listener)
        onDispose { view.viewTreeObserver.removeOnPreDrawListener(listener) }
    }
}
