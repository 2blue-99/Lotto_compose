package com.lucky_lotto.mvi_test.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

/** 둥근 네모 안 아이콘 */
@Composable
fun IconTile(@DrawableRes icon: Int, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 38.dp, light: Boolean = false) {
    Box(
        modifier.size(size).clip(LottoRadius.S).background(if (light) LottoColor.White else LottoColor.Paper),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), null, Modifier.size(size * 0.55f), tint = if (light) LottoColor.Green else LottoColor.Ink2)
    }
}

/** 설정 맨 위 커피 후원 상자. 이 화면에서 혼자 따뜻한 색이라 눈에 띈다 */
@Composable
fun CoffeeCard(onClick: () -> Unit, busy: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .shadow(10.dp, LottoRadius.Dialog, ambientColor = LottoColor.CoffeeShadow, spotColor = LottoColor.CoffeeShadow)
            .clip(LottoRadius.Dialog)
            .background(Brush.linearGradient(listOf(LottoColor.CoffeeTop, LottoColor.CoffeeBottom)))
            .padding(LottoSpace.XXL),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.art_coffee), null, Modifier.size(70.dp))
            Column(Modifier.padding(start = LottoSpace.L)) {
                Text("개발자에게 커피 한 잔", style = LottoType.TitleM, color = LottoColor.Ink)
                Text("앱이 도움이 되셨다면\n커피 한 잔으로 응원해 주세요", style = LottoType.BodyS, color = LottoColor.Ink2, modifier = Modifier.padding(top = LottoSpace.XS))
            }
        }
        LottoButton(if (busy) "결제 창을 여는 중" else "후원하기", onClick, Modifier.fillMaxWidth().padding(top = LottoSpace.XL), height = LottoSize.Button, textStyle = LottoType.Headline, shape = LottoRadius.L, enabled = !busy)
    }
}

/** 설정 흰 묶음 */
@Composable
fun SettingGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(LottoRadius.Box).background(LottoColor.White), content = content)
}

/** 설정 한 줄(68dp · 18sp) */
@Composable
fun SettingRow(
    @DrawableRes icon: Int,
    title: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    showDivider: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Column(modifier) {
        if (showDivider) HorizontalDivider(Modifier.padding(start = 68.dp), color = LottoColor.Hair)
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = LottoSize.SettingRow)
                .then(if (onClick != null) Modifier.pressable(onClick = onClick) else Modifier)
                .padding(horizontal = LottoSpace.XL),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTile(icon)
            Spacer(Modifier.width(LottoSpace.ML))
            Text(title, style = LottoType.BodyStrong, color = LottoColor.Ink, modifier = Modifier.weight(1f))
            if (value != null) Text(value, style = LottoType.Body, color = LottoColor.Mute)
            if (onClick != null) Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(20.dp), tint = LottoColor.Arrow)
        }
    }
}

/** 화면 맨 아래 작은 안내 */
@Composable
fun FootNote(text: String, modifier: Modifier = Modifier) {
    Text(text, style = LottoType.Caption, color = LottoColor.Faint, modifier = modifier.padding(vertical = LottoSpace.XXL))
}

/** 칸 사이 빈 공간 */
@Composable
fun Gap(h: androidx.compose.ui.unit.Dp) = Spacer(Modifier.height(h))
