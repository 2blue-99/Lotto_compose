package com.lucky_lotto.mvi_test.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lucky_lotto.domain.lotto.Round
import com.lucky_lotto.domain.lotto.RoundCalendar
import com.lucky_lotto.domain.lotto.TextFormat
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

/** 홈 위쪽: 로고 · 「행운로또」 · QR · 설정 */
@Composable
fun BrandBar(onQr: () -> Unit, onSettings: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().statusBarsPadding().height(LottoSize.TopBar).padding(start = LottoSpace.XXXL, end = LottoSpace.SM),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(R.drawable.art_logo), null, Modifier.size(28.dp))
        Spacer(Modifier.width(LottoSpace.S))
        Text("행운로또", style = LottoType.Headline.copy(letterSpacing = (-0.6).sp, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold), color = LottoColor.White, modifier = Modifier.weight(1f))
        LottoIconButton(R.drawable.ic_qr, "QR 당첨 확인", onQr, tint = LottoColor.White, iconSize = 24.dp)
        LottoIconButton(R.drawable.ic_settings, "설정", onSettings, tint = LottoColor.White, iconSize = 24.dp)
    }
}

/** 티켓 모양: 둥근 네모의 점선 높이 양옆을 반달로 파낸다. 파낸 자리로 뒤 바탕이 그대로 보인다(0028) */
private val TicketShape = object : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = with(density) {
        val body = Path().apply { addOutline(LottoRadius.Box.createOutline(size, layoutDirection, density)) }
        val y = 74.dp.toPx()
        val r = 9.dp.toPx()
        val holes = Path().apply {
            addOval(Rect(Offset(0f, y), r))
            addOval(Rect(Offset(size.width, y), r))
        }
        Outline.Generic(Path.combine(PathOperation.Difference, body, holes))
    }
}

/**
 * 홈 회차 티켓 카드. [round] 가 null 이면 불러오는 중(회색 빈 공).
 */
@Composable
fun RoundTicketCard(round: Round?, isLatest: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .shadow(16.dp, LottoRadius.Box, clip = false, ambientColor = LottoColor.GreenShadow, spotColor = LottoColor.GreenShadow)
            .clip(TicketShape)
            .background(LottoColor.White)
            .pressable(onClick = onClick),
    ) {
        Column {
            Row(Modifier.fillMaxWidth().height(74.dp).padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    buildAnnotatedString {
                        append(round?.no?.toString() ?: "····")
                        withStyle(SpanStyle(fontSize = 20.sp)) { append("회") }
                    },
                    style = LottoType.Display, color = LottoColor.Ink,
                )
                if (isLatest && round != null) {
                    Text(
                        "최신", style = LottoType.CaptionBold, color = LottoColor.White,
                        modifier = Modifier.padding(start = LottoSpace.S).clip(LottoRadius.XS).background(LottoColor.Green).padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(round?.let { RoundCalendar.monthDay(it.date) } ?: "", style = LottoType.BodyS, color = LottoColor.Mute)
            }
            DashedDivider(Modifier.padding(horizontal = LottoSpace.L), color = LottoColor.Line)
            Column(Modifier.padding(start = LottoSpace.ML, end = LottoSpace.ML, top = 22.dp, bottom = 20.dp)) {
                BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    // 공 7개 + 사이 간격 7칸 + 「+」 글자가 한 줄에 들어가게
                    val ball = minOf(LottoSize.BallHome, (maxWidth - 44.dp) / 7)
                    if (round == null) LoadingBalls(ball, 4.dp)
                    else WinningBalls(round.numbers, round.bonus, ball, 4.dp)
                }
                Row(Modifier.fillMaxWidth().padding(top = LottoSpace.XL, start = 6.dp, end = 6.dp).heightIn(min = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                    when {
                        round == null -> Text("불러오는 중", style = LottoType.Body, color = LottoColor.Faint)
                        round.firstWinners == 0 -> Text("1등 당첨자 없음", style = LottoType.Body, color = LottoColor.Mute)
                        else -> {
                            Text("1등 · ${round.firstWinners}명", style = LottoType.BodyS, color = LottoColor.Mute, modifier = Modifier.weight(1f))
                            Text(TextFormat.money(round.firstPrizeEach), style = LottoType.TitleM, color = LottoColor.Ink)
                        }
                    }
                }
            }
        }
    }
}

/** 위로 올렸을 때 남는 「1254회 + 작은 공」 한 줄 */
@Composable
fun MiniRoundStrip(round: Round, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text("${round.no}회", style = LottoType.Headline.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold), color = LottoColor.White)
        Spacer(Modifier.width(LottoSpace.SM))
        WinningBalls(round.numbers, round.bonus, LottoSize.BallMini, 3.dp, plusColor = LottoColor.White)
    }
}

/** 홈 가운데 흰 타일(행운 추첨 · 고수 추첨 · 1등 지도) */
@Composable
fun HomeTile(title: String, @DrawableRes art: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .height(LottoSize.Tile)
            .shadow(6.dp, LottoRadius.XL, ambientColor = LottoColor.GreenShadow, spotColor = LottoColor.GreenShadow)
            .clip(LottoRadius.XL)
            .background(LottoColor.White)
            .pressable(onClick = onClick)
            .padding(start = LottoSpace.M, end = LottoSpace.M, top = LottoSpace.ML, bottom = 13.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Image(painterResource(art), null, Modifier.size(40.dp))
        Text(title, style = LottoType.BodyLBold, color = LottoColor.Ink)
    }
}

/** 기록이 없을 때 빈 용지(0043) */
@Composable
fun EmptyRecordSlip(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().tornPaper().padding(top = LottoSpace.Huge, bottom = LottoSpace.Huge), contentAlignment = Alignment.Center) {
        Text("행운의 주인공은 당신", style = LottoType.BodyL, color = LottoColor.Mute)
    }
}

/**
 * 회차 고르기(홈 카드를 누르면 아래에서 올라옴). 최신이 맨 위.
 */
@Composable
fun RoundListSheet(
    visible: Boolean,
    rounds: List<Round>,
    current: Int?,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    if (visible) androidx.activity.compose.BackHandler(onBack = onDismiss)
    androidx.compose.animation.AnimatedVisibility(
        visible,
        enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion.FAST)),
        exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion.FAST)),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .background(LottoColor.Scrim)
                .pressable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter,
        ) {
            val newest = remember(rounds) { rounds.asReversed() }
            val start = remember(newest, current) { newest.indexOfFirst { it.no == current }.coerceAtLeast(0) }
            val state = androidx.compose.foundation.lazy.rememberLazyListState((start - 2).coerceAtLeast(0))
            Column(
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.72f)
                    .animateEnterExit(
                        enter = androidx.compose.animation.slideInVertically(androidx.compose.animation.core.tween(com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion.NORMAL)) { it / 3 },
                        exit = androidx.compose.animation.slideOutVertically(androidx.compose.animation.core.tween(com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion.FAST)) { it / 3 },
                    )
                    .clip(LottoRadius.Panel)
                    .background(LottoColor.White)
                    .androidxClickBlock()
                    .navigationBarsPadding(),
            ) {
                Row(Modifier.fillMaxWidth().padding(start = LottoSpace.XXL, end = LottoSpace.S, top = LottoSpace.M), verticalAlignment = Alignment.CenterVertically) {
                    Text("회차 고르기", style = LottoType.TitleS, color = LottoColor.Ink, modifier = Modifier.weight(1f))
                    LottoIconButton(R.drawable.ic_close, "닫기", onDismiss, tint = LottoColor.Mute)
                }
                androidx.compose.foundation.lazy.LazyColumn(state = state, modifier = Modifier.fillMaxWidth().weight(1f)) {
                    items(newest.size, key = { newest[it].no }) { i ->
                        val r = newest[i]
                        val on = r.no == current
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .background(if (on) LottoColor.GreenSoft else LottoColor.White)
                                .pressable { onSelect(r.no) }
                                .padding(horizontal = LottoSpace.XXL),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${r.no}회", style = LottoType.BodyStrong, color = if (on) LottoColor.GreenDeep else LottoColor.Ink, modifier = Modifier.width(92.dp))
                            Text(RoundCalendar.longDate(r.date), style = LottoType.Body, color = LottoColor.Mute, modifier = Modifier.weight(1f))
                            if (on) Icon(painterResource(R.drawable.ic_check), null, Modifier.size(20.dp), tint = LottoColor.Green)
                        }
                    }
                }
            }
        }
    }
}

/** 판 안을 눌러도 바깥(닫기)으로 전달되지 않게 */
@Composable
private fun Modifier.androidxClickBlock(): Modifier = this.then(
    Modifier.clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) { }
)
