package com.lucky_lotto.mvi_test.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.lucky_lotto.domain.lotto.GameStats
import com.lucky_lotto.domain.lotto.GosuCondition
import com.lucky_lotto.domain.lotto.TextFormat
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

private val LETTERS = listOf("A", "B", "C", "D", "E")

/**
 * 로또 용지 모양: 위 가장자리에 작은 반달 홈. [cut] = 뒤 바탕색.
 */
fun Modifier.slipPaper(cut: Color): Modifier = this
    .clip(LottoRadius.Slip)
    .background(LottoColor.Slip)
    .border(1.dp, LottoColor.SlipBorder, LottoRadius.Slip)
    .drawWithContent {
        drawContent()
        val step = 10.dp.toPx()
        val r = 3.4.dp.toPx()
        var x = 5.dp.toPx()
        while (x < size.width) {
            drawCircle(cut, r, Offset(x, -1.dp.toPx()))
            x += step
        }
    }

/** 점선 가로줄 */
@Composable
fun DashedDivider(modifier: Modifier = Modifier, color: Color = LottoColor.SlipDash) {
    Canvas(modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())),
        )
    }
}

/** 총합 · 홀짝 · 고저 한 줄. 값은 domain 계산 결과 */
@Composable
fun StatsLine(stats: GameStats, modifier: Modifier = Modifier) {
    val text = buildAnnotatedString {
        fun part(label: String, value: String) {
            append("$label ")
            withStyle(SpanStyle(color = LottoColor.Ink2, fontWeight = FontWeight.SemiBold)) { append(value) }
        }
        part(GosuCondition.NAME_SUM, stats.sum.toString()); append(" · ")
        part(GosuCondition.NAME_ODD_EVEN, stats.oddEvenText); append(" · ")
        part(GosuCondition.NAME_HIGH_LOW, stats.highLowText)
    }
    Text(text, style = LottoType.BodyS, color = LottoColor.Mute, modifier = modifier)
}

/** 결과 용지 한 줄의 상태 */
data class ResultRowUi(
    val numbers: List<Int>,
    val stats: GameStats,
    /** 지금 보이는 공 개수(0~6). 6이면 지표 줄도 보인다 */
    val shown: Int = 6,
)

/**
 * 추첨 결과 용지(A~E). 게임마다 큰 공 6개 + 총합 · 홀짝 · 고저 한 줄. 눌러도 펼쳐지지 않는다(0016).
 * @param tags 고수 추첨에서 고른 조건. 맨 위에 모두 보여 준다(0026)
 */
@Composable
fun ResultSlip(rows: List<ResultRowUi>, cut: Color, modifier: Modifier = Modifier, tags: List<String> = emptyList()) {
    Column(modifier.fillMaxWidth().slipPaper(cut).padding(vertical = LottoSpace.XXS)) {
        if (tags.isNotEmpty()) {
            ConditionTags(tags, expanded = true, Modifier.fillMaxWidth().padding(horizontal = LottoSpace.ML, vertical = LottoSpace.M))
            DashedDivider()
        }
        rows.forEachIndexed { i, row ->
            Column(Modifier.fillMaxWidth().padding(start = LottoSpace.ML, end = LottoSpace.M, top = 11.dp, bottom = LottoSpace.SM)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LottoSpace.S)) {
                    Text(LETTERS[i], style = LottoType.BodyBold.copy(fontWeight = FontWeight.Bold), color = LottoColor.SlipLetter, modifier = Modifier.width(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        row.numbers.forEachIndexed { k, n ->
                            if (k < row.shown) PopBall(n, LottoSize.BallResult) else BallSlot(LottoSize.BallResult)
                        }
                    }
                }
                AnimatedVisibility(row.shown >= 6, enter = fadeIn(tween(LottoMotion.NORMAL)), exit = fadeOut(tween(0))) {
                    StatsLine(row.stats, Modifier.padding(start = 24.dp, top = LottoSpace.S))
                }
                if (row.shown < 6) Spacer(Modifier.height(LottoSpace.S + 20.dp))
            }
            if (i < rows.lastIndex) DashedDivider(Modifier.padding(horizontal = 0.dp))
        }
    }
}

/**
 * 홈 추첨 기록 용지(위아래를 뜯어낸 모양, 0022). 누르면 그 자리에서 [복사] [공유] [삭제]가 펼쳐진다(0014).
 * @param tags 고수 추첨 조건 태그. 비어 있으면(행운) [title] 을 글자로 보여 준다(0024)
 * @param art 이 번호를 뽑은 추첨 버튼과 같은 그림. [artLabel] = 화면을 읽어 주는 기능이 읽을 이름
 */
@Composable
fun RecordSlip(
    @DrawableRes art: Int,
    artLabel: String,
    title: String,
    tags: List<String>,
    noCondition: Boolean,
    date: String,
    games: List<List<Int>>,
    expanded: Boolean,
    onClick: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .tornPaper()
            .pressable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .padding(horizontal = LottoSpace.XL, vertical = LottoSpace.XL),
    ) {
        // 접혀 있으면 두 줄까지, 누르면 조건과 키워드를 끝까지 보여 준다(0024)
        Row(
            Modifier.fillMaxWidth().animateContentSize(tween(LottoMotion.NORMAL, easing = LottoMotion.Standard)).padding(bottom = LottoSpace.S),
            horizontalArrangement = Arrangement.spacedBy(LottoSpace.S),
        ) {
            Image(painterResource(art), artLabel, Modifier.size(LottoSize.RecordHead))
            if (tags.isEmpty()) {
                Box(Modifier.weight(1f).heightIn(min = LottoSize.RecordHead), contentAlignment = Alignment.CenterStart) {
                    Text(
                        title, style = LottoType.BodyBold, color = LottoColor.Ink, modifier = Modifier.padding(vertical = LottoSpace.XXS),
                        maxLines = if (expanded) Int.MAX_VALUE else 2, overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                ConditionTags(tags, expanded, Modifier.weight(1f), quiet = noCondition)
            }
            Box(Modifier.heightIn(min = LottoSize.RecordHead), contentAlignment = Alignment.Center) {
                Text(date, style = LottoType.Caption, color = LottoColor.Mute)
            }
        }
        DashedDivider(color = LottoColor.SlotDash)
        Spacer(Modifier.height(LottoSpace.XS))
        games.forEachIndexed { i, g ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                Text(LETTERS[i], style = LottoType.Mono, color = LottoColor.SlipLetter, modifier = Modifier.padding(end = LottoSpace.L))
                g.forEach { Text(TextFormat.twoDigits(it), style = LottoType.Mono, color = LottoColor.SlipText, maxLines = 1, modifier = Modifier.weight(1f)) }
            }
        }
        // 버튼 줄이 위에서 아래로 펼쳐지며 나타나고, 거꾸로 접히며 사라진다
        AnimatedVisibility(
            expanded,
            enter = expandVertically(tween(LottoMotion.NORMAL, easing = LottoMotion.Standard), expandFrom = Alignment.Top) +
                fadeIn(tween(LottoMotion.NORMAL)) +
                slideInVertically(tween(LottoMotion.NORMAL, easing = LottoMotion.Standard)) { -it / 3 },
            exit = shrinkVertically(tween(LottoMotion.FAST, easing = LottoMotion.Standard), shrinkTowards = Alignment.Top) +
                fadeOut(tween(LottoMotion.FAST)) +
                slideOutVertically(tween(LottoMotion.FAST)) { -it / 3 },
        ) {
            Row(Modifier.fillMaxWidth().padding(top = LottoSpace.SM), horizontalArrangement = Arrangement.spacedBy(LottoSpace.XS)) {
                LottoButton("복사", onCopy, Modifier.weight(1f), tone = ButtonTone.Sub, height = LottoSize.ActionButton, textStyle = LottoType.BodySBold, shape = LottoRadius.S)
                LottoButton("공유", onShare, Modifier.weight(1f), tone = ButtonTone.Sub, height = LottoSize.ActionButton, textStyle = LottoType.BodySBold, shape = LottoRadius.S)
                LottoButton("삭제", onDelete, Modifier.weight(1f), tone = ButtonTone.Sub, height = LottoSize.ActionButton, textStyle = LottoType.BodySBold, shape = LottoRadius.S, textColor = LottoColor.DangerText)
            }
        }
    }
}
