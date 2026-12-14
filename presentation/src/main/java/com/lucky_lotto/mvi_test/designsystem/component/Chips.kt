package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lucky_lotto.domain.lotto.ConditionChip
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

/**
 * 고수 추첨 옵션 칩(홀짝 · 고저 · 총합 · 번호 퍼짐 · 연속). [badge] = 「1등 최다」(0016).
 */
@Composable
fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
) {
    val bg by animateColorAsState(if (selected) LottoColor.StageTop else LottoColor.White, tween(LottoMotion.FAST), label = "bg")
    Box(modifier.padding(top = 10.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(LottoSize.Chip)
                .clip(LottoRadius.M)
                .background(bg)
                .border(if (selected) 2.dp else 1.2.dp, if (selected) LottoColor.Green else LottoColor.Line, LottoRadius.M)
                .pressable(role = Role.RadioButton, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, style = LottoType.BodyLBold, color = if (selected) LottoColor.GreenDeep else LottoColor.Ink)
        }
        if (badge != null) {
            Text(
                badge,
                style = LottoType.Small.copy(fontWeight = FontWeight.Bold),
                color = LottoColor.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-9).dp)
                    .clip(LottoRadius.Pill)
                    .background(LottoColor.Green)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            )
        }
    }
}

/** 칩 여러 개를 한 줄에 같은 폭으로 */
@Composable
fun <T> OptionChipRow(
    options: List<T>,
    label: (T) -> String,
    selected: (T) -> Boolean,
    onClick: (T) -> Unit,
    badge: (T) -> String? = { null },
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LottoSpace.XS)) {
        options.forEach { o -> OptionChip(label(o), selected(o), { onClick(o) }, Modifier.weight(1f), badge(o)) }
    }
}

/** 아래 판의 고른 조건 칩: 「7, 34 넣음 ×」 · 「홀:짝 3:3 ×」 · 「2쌍까지 ×」(0025) */
@Composable
fun ConditionChipView(chip: ConditionChip, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .height(38.dp)
            .clip(LottoRadius.Pill)
            .background(LottoColor.GreenSoft)
            .padding(start = 13.dp, end = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            buildAnnotatedString {
                append(chip.shortText)
                val at = chip.shortText.indexOf(chip.value)
                if (at >= 0) addStyle(SpanStyle(fontWeight = FontWeight.ExtraBold), at, at + chip.value.length)
            },
            style = LottoType.Body.copy(fontSize = LottoType.Caption.fontSize * 1.04f, fontWeight = FontWeight.SemiBold),
            color = LottoColor.GreenDeep,
        )
        Box(
            Modifier.size(28.dp).clip(LottoRadius.Pill).pressable(onClick = onRemove),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_close), "${chip.text} 조건 지우기", Modifier.size(13.dp), tint = LottoColor.GreenDeep.copy(alpha = 0.7f))
        }
    }
}

/** 행운 추첨 키워드 칩. 추천은 앞에 작은 그림 [icon], 전에 쓴 키워드는 [onRemove] 로 ×. 지금 쪽지에 적힌 말이면 [selected] (0027) */
@Composable
fun KeywordChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: Int? = null, selected: Boolean = false, onRemove: (() -> Unit)? = null) {
    Row(
        modifier
            .height(LottoSize.KeywordChip)
            .clip(LottoRadius.Pill)
            .background(if (selected) LottoColor.GreenSoft else LottoColor.White)
            .border(1.2.dp, if (selected) LottoColor.Green else LottoColor.Line, LottoRadius.Pill)
            .pressable(onClick = onClick)
            .padding(start = if (icon != null) LottoSpace.SM else 13.dp, end = if (onRemove != null) 3.dp else LottoSpace.M),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LottoSpace.XXS),
    ) {
        if (icon != null) Image(painterResource(icon), null, Modifier.size(17.dp))
        // ×가 먼저 자리를 잡고, 글자는 남은 폭에서 …로 줄인다
        Text(text, style = LottoType.Label.copy(fontWeight = FontWeight.SemiBold), color = if (selected) LottoColor.GreenDeep else LottoColor.Ink2, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
        if (onRemove != null) {
            Box(Modifier.size(30.dp).clip(LottoRadius.Pill).pressable(onClick = onRemove), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_close), "$text 지우기", Modifier.size(13.dp), tint = LottoColor.Faint)
            }
        }
    }
}

/** 기간 고르기(3개월 · 6개월 · 1년 · 3년 · 10년) */
@Composable
fun <T> SegmentTabs(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(LottoRadius.S).background(LottoColor.Paper).padding(3.dp),
    ) {
        options.forEach { o ->
            val on = o == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(38.dp)
                    .then(if (on) Modifier.shadow(2.dp, LottoRadius.S) else Modifier)
                    .clip(LottoRadius.S)
                    .background(if (on) LottoColor.White else LottoColor.Paper)
                    .pressable(role = Role.Tab) { onSelect(o) },
                contentAlignment = Alignment.Center,
            ) {
                Text(label(o), style = if (on) LottoType.BodyBold.copy(fontWeight = FontWeight.Bold) else LottoType.BodyBold, color = if (on) LottoColor.Ink else LottoColor.Mute)
            }
        }
    }
}

/** 넣을 번호 · 뺄 번호 고르기 */
@Composable
fun <T> PillTabs(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(LottoSpace.S)) {
        options.forEach { o ->
            val on = o == selected
            Box(
                Modifier
                    .height(40.dp)
                    .clip(LottoRadius.Pill)
                    .background(if (on) LottoColor.StageTop else LottoColor.Paper)
                    .then(if (on) Modifier.border(1.5.dp, LottoColor.Green, LottoRadius.Pill) else Modifier)
                    .pressable(role = Role.Tab) { onSelect(o) }
                    .padding(horizontal = LottoSpace.L),
                contentAlignment = Alignment.Center,
            ) {
                Text(label(o), style = LottoType.BodyBold, color = if (on) LottoColor.GreenDeep else LottoColor.Mute)
            }
        }
    }
}
