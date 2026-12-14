package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

private const val COLLAPSED_LINES = 2

/** 기록에 붙는 조건 태그 하나. [quiet] = 회색(「조건 없음」 · 「외 2개」) */
@Composable
fun ConditionTag(text: String, modifier: Modifier = Modifier, quiet: Boolean = false) {
    Text(
        text,
        style = LottoType.BodySBold,
        color = if (quiet) LottoColor.Ink2 else LottoColor.GreenDeep,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(LottoRadius.XS)
            .background(if (quiet) LottoColor.Paper else LottoColor.GreenSoft)
            .padding(horizontal = LottoSpace.S, vertical = LottoSpace.XXS),
    )
}

/**
 * 조건 태그 묶음(0024). 접혀 있으면 두 줄까지만 놓고 남은 수를 「외 2개」로 알려 준다. [expanded] 면 모두 보여 준다.
 */
@Composable
fun ConditionTags(tags: List<String>, expanded: Boolean, modifier: Modifier = Modifier, quiet: Boolean = false) {
    SubcomposeLayout(modifier) { constraints ->
        val gap = LottoSpace.XS.roundToPx()
        val width = constraints.maxWidth
        val loose = Constraints(maxWidth = width)
        val all = subcompose("tags") { tags.forEach { ConditionTag(it, quiet = quiet) } }.map { it.measure(loose) }

        // 왼쪽부터 놓다가 자리가 없으면 다음 줄로
        fun lines(items: List<Placeable>): List<List<Placeable>> {
            val out = mutableListOf<MutableList<Placeable>>()
            var x = 0
            items.forEach { p ->
                if (out.isEmpty() || x + gap + p.width > width) { out += mutableListOf(p); x = p.width }
                else { out.last() += p; x += gap + p.width }
            }
            return out
        }

        var shown = lines(all)
        if (!expanded && shown.size > COLLAPSED_LINES) {
            // 「외 N개」까지 두 줄에 들어갈 때까지 뒤에서부터 하나씩 뺀다
            var keep = shown.take(COLLAPSED_LINES).sumOf { it.size }
            while (true) {
                val more = subcompose("more$keep") { ConditionTag("외 ${all.size - keep}개", quiet = true) }.map { it.measure(loose) }
                shown = lines(all.take(keep) + more)
                if (shown.size <= COLLAPSED_LINES || keep <= 1) break
                keep--
            }
        }

        val rowHeight = shown.maxOfOrNull { row -> row.maxOf { it.height } } ?: 0
        val height = if (shown.isEmpty()) 0 else shown.size * rowHeight + (shown.size - 1) * gap
        layout(width, height.coerceIn(constraints.minHeight, constraints.maxHeight)) {
            shown.forEachIndexed { i, row ->
                var x = 0
                row.forEach { p -> p.placeRelative(x, i * (rowHeight + gap)); x += p.width + gap }
            }
        }
    }
}
