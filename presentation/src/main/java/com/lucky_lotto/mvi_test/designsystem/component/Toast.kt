package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType
import kotlinx.coroutines.delay

/** 아래에서 올라왔다가 사라지는 짧은 알림 */
@Stable
class ToastState {
    var message by mutableStateOf<String?>(null); private set
    var check by mutableStateOf(false); private set
    var id by mutableStateOf(0); private set

    fun show(message: String, check: Boolean = false) {
        this.message = message; this.check = check; id++
    }

    internal fun hide() { message = null }
}

val LocalToast = staticCompositionLocalOf { ToastState() }

@Composable
fun ToastHost(state: ToastState, modifier: Modifier = Modifier) {
    LaunchedEffect(state.id) {
        if (state.message != null) { delay(1800); state.hide() }
    }
    Box(modifier.fillMaxSize().navigationBarsPadding().padding(bottom = 110.dp), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(
            visible = state.message != null,
            enter = fadeIn(tween(LottoMotion.FAST)) + slideInVertically(tween(LottoMotion.NORMAL)) { it / 2 },
            exit = fadeOut(tween(LottoMotion.FAST)) + slideOutVertically(tween(LottoMotion.NORMAL)) { it / 2 },
        ) {
            Row(
                Modifier.padding(horizontal = 24.dp).clip(LottoRadius.S).background(LottoColor.Toast).padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.check) Icon(painterResource(R.drawable.ic_check), null, Modifier.size(16.dp), tint = LottoColor.White)
                Text(state.message.orEmpty(), style = LottoType.Body, color = LottoColor.White)
            }
        }
    }
}
