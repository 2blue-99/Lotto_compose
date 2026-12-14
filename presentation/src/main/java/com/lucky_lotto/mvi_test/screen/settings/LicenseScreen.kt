package com.lucky_lotto.mvi_test.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.designsystem.component.LottoTopBar
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

private data class License(val name: String, val owner: String, val license: String)

/** 앱이 쓰는 오픈소스와 라이선스 */
private val LICENSES = listOf(
    License("Jetpack Compose · AndroidX", "Google", "Apache License 2.0"),
    License("Room · DataStore · Navigation", "Google", "Apache License 2.0"),
    License("Hilt (Dagger)", "Google", "Apache License 2.0"),
    License("CameraX", "Google", "Apache License 2.0"),
    License("Accompanist", "Google", "Apache License 2.0"),
    License("Maps Compose", "Google", "Apache License 2.0"),
    License("Kotlin · Kotlin Coroutines", "JetBrains", "Apache License 2.0"),
    License("Retrofit · OkHttp", "Square", "Apache License 2.0"),
    License("Gson", "Google", "Apache License 2.0"),
    License("Timber", "Jake Wharton", "Apache License 2.0"),
    License("Pretendard", "길형진(orioncactus)", "SIL Open Font License 1.1"),
    License("Google Play 서비스 · Firebase · ML Kit · AdMob · Play 결제", "Google", "Android 소프트웨어 개발 키트 라이선스"),
)

@Composable
fun LicenseScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(LottoColor.Paper)) {
        LottoTopBar("오픈소스 라이선스", onBack, background = LottoColor.Paper)
        LazyColumn(Modifier.weight(1f).navigationBarsPadding().padding(horizontal = LottoSpace.L)) {
            item {
                Text(
                    "Apache License 2.0 전문: www.apache.org/licenses/LICENSE-2.0\nSIL Open Font License 1.1 전문: openfontlicense.org",
                    style = LottoType.BodyS, color = LottoColor.Mute, modifier = Modifier.padding(start = LottoSpace.XXS, top = 6.dp, bottom = LottoSpace.M),
                )
            }
            itemsIndexed(LICENSES) { i, l ->
                val shape = when {
                    LICENSES.size == 1 -> LottoRadius.Box
                    i == 0 -> androidx.compose.foundation.shape.RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    i == LICENSES.lastIndex -> androidx.compose.foundation.shape.RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                    else -> androidx.compose.foundation.shape.RoundedCornerShape(0.dp)
                }
                Column(Modifier.fillMaxWidth().clip(shape).background(LottoColor.White)) {
                    if (i > 0) HorizontalDivider(Modifier.padding(horizontal = LottoSpace.XL), color = LottoColor.Hair)
                    Column(Modifier.padding(horizontal = LottoSpace.XL, vertical = LottoSpace.ML)) {
                        Text(l.name, style = LottoType.BodyLBold, color = LottoColor.Ink)
                        Text("${l.owner} · ${l.license}", style = LottoType.BodyS, color = LottoColor.Mute, modifier = Modifier.padding(top = 3.dp))
                    }
                }
            }
            item { androidx.compose.foundation.layout.Spacer(Modifier.padding(bottom = 30.dp)) }
        }
    }
}
