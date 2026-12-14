package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.offset
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lucky_lotto.domain.lotto.ConditionChip
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

/** 그래프 아래 많이 나온 번호 6개. 왼쪽이 덜 나온 번호, 맨 오른쪽이 가장 많이 나온 번호(「최다」). 누르면 넣을 번호(0020) */
@Composable
fun TopNumberRow(numbers: List<Int>, countOf: (Int) -> Int, selected: Set<Int>, onClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(top = LottoSpace.ML), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        // 나온 횟수가 같으면 작은 번호가 왼쪽
        val ordered = numbers.sortedWith(compareBy<Int>({ countOf(it) }, { it }))
        // 가장 많이 나온 횟수와 같은 번호는 모두 「최다」
        val top = ordered.maxOfOrNull(countOf)
        ordered.forEach { n ->
            val best = countOf(n) == top
            val on = n in selected
            Column(
                Modifier
                    .weight(1f)
                    .clip(LottoRadius.M)
                    .background(if (on) LottoColor.GreenSoft else LottoColor.White)
                    .pressable { onClick(n) }
                    .padding(top = 6.dp, bottom = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                LottoBall(n, LottoSize.BallTop, ring = on)
                Text(
                    "${countOf(n)}번", style = if (on || best) LottoType.CaptionBold else LottoType.Caption,
                    color = if (on || best) LottoColor.GreenDeep else LottoColor.Mute, softWrap = false,
                )
                // 칸이 좁아 「최다」는 횟수 아래 한 줄로. 다른 칸도 같은 높이가 되게 자리는 늘 둔다
                Text("최다", style = LottoType.Micro, color = LottoColor.GreenDeep, modifier = Modifier.offset(y = (-5).dp).alpha(if (best) 1f else 0f))
            }
        }
    }
}

/** 접고 펴는 흰 상자(번호 직접 고르기). 오른쪽에 초록색으로 고른 개수나 「펼치기」 「접기」, 화살표가 돌아간다(0026) */
@Composable
fun CollapsibleBox(
    title: String,
    summary: String?,
    open: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val angle by animateFloatAsState(if (open) 180f else 0f, tween(LottoMotion.NORMAL), label = "chev")
    Column(modifier.fillMaxWidth().clip(LottoRadius.Box).background(LottoColor.White)) {
        Row(
            Modifier.fillMaxWidth().pressable(onClick = onToggle).padding(horizontal = LottoSpace.L, vertical = LottoSpace.XL),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = LottoType.Headline, color = LottoColor.Ink, modifier = Modifier.weight(1f))
            val action = if (open) "접기" else "펼치기"
            Text(summary ?: action, style = LottoType.BodySBold, color = LottoColor.GreenDeep, modifier = Modifier.padding(end = 5.dp))
            Icon(painterResource(R.drawable.ic_chevron_down), if (summary != null) action else null, Modifier.size(22.dp).rotate(angle), tint = LottoColor.Green)
        }
        // 제목 바로 아래에서부터 아래쪽으로 펼쳐지고, 접을 때는 위로 말려 들어간다
        AnimatedVisibility(
            open,
            enter = expandVertically(tween(LottoMotion.SLOW, easing = LottoMotion.Standard), expandFrom = Alignment.Top) + fadeIn(tween(LottoMotion.SLOW)),
            exit = shrinkVertically(tween(LottoMotion.NORMAL, easing = LottoMotion.Standard), shrinkTowards = Alignment.Top) + fadeOut(tween(LottoMotion.FAST)),
        ) {
            Column(Modifier.padding(start = LottoSpace.L, end = LottoSpace.L, bottom = LottoSpace.XL), content = content)
        }
    }
}

/**
 * 고수 추첨 아래 판. 고른 조건이 없으면 버튼만 떠 있고,
 * 있으면 흰 판에 [모두 끄기] + × 칩 + 버튼(gosu-draw.html).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConditionDock(
    chips: List<ConditionChip>,
    onRemove: (String) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
    button: @Composable () -> Unit,
) {
    val has = chips.isNotEmpty()
    Box(modifier.fillMaxWidth()) {
        if (!has) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(Brush.verticalGradient(0f to LottoColor.Paper.copy(alpha = 0f), 0.5f to LottoColor.Paper)),
            )
        }
        Column(
            Modifier
                .fillMaxWidth()
                .then(
                    if (has) Modifier.panelSurface() else Modifier
                )
                .animateContentSize(tween(LottoMotion.NORMAL))
                .navigationBarsPadding()
                .padding(start = LottoSpace.L, end = LottoSpace.L, top = if (has) LottoSpace.ML else LottoSpace.XXL, bottom = LottoSpace.XXXL),
        ) {
            if (has) {
                FlowRow(
                    Modifier.fillMaxWidth().padding(bottom = LottoSpace.M),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        Modifier.size(38.dp).clip(LottoRadius.Pill).background(LottoColor.Paper).pressable(onClick = onReset),
                        contentAlignment = Alignment.Center,
                    ) { Icon(painterResource(R.drawable.ic_reset), "조건 모두 끄기", Modifier.size(18.dp), tint = LottoColor.Mute) }
                    chips.forEach { c ->
                        androidx.compose.runtime.key(c.kind) {
                            AnimatedVisibility(true, enter = scaleIn(tween(LottoMotion.FAST)) + fadeIn(tween(LottoMotion.FAST)), exit = scaleOut() + fadeOut()) {
                                ConditionChipView(c, { onRemove(c.kind) })
                            }
                        }
                    }
                }
            }
            button()
        }
    }
}
