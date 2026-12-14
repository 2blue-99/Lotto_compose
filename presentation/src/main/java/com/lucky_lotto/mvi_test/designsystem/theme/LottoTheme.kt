package com.lucky_lotto.mvi_test.designsystem.theme

import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/** 휴대폰 설정 「애니메이션 줄이기」(애니메이션 배율 0)를 켰는지 */
val LocalReduceMotion = staticCompositionLocalOf { false }

@Composable
fun LottoTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val reduce = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
    CompositionLocalProvider(LocalReduceMotion provides reduce) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = LottoColor.Green,
                onPrimary = LottoColor.White,
                background = LottoColor.White,
                surface = LottoColor.White,
                onSurface = LottoColor.Ink,
                onBackground = LottoColor.Ink,
            ),
            content = content,
        )
    }
}
