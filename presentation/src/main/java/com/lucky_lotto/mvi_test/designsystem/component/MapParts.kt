package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lucky_lotto.domain.lotto.StoreGroup
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

/** 화살표로 회차 넘기기. 가운데 제목을 누르면 회차 목록을 연다(0035) */
@Composable
fun RoundStepper(
    title: String,
    subtitle: String,
    canPrev: Boolean,
    canNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onTitleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth().padding(start = LottoSpace.SM, end = LottoSpace.SM, top = LottoSpace.XXS, bottom = LottoSpace.ML), verticalAlignment = Alignment.CenterVertically) {
        RoundIconButton(R.drawable.ic_chevron_left, "이전 회차", onPrev, size = LottoSize.RoundArrow, enabled = canPrev, shape = LottoRadius.L)
        Column(
            Modifier.weight(1f).padding(horizontal = LottoSpace.S).clip(LottoRadius.M).pressable(onClick = onTitleClick).padding(vertical = LottoSpace.XXS),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // 화살표 폭만큼 왼쪽을 비워 글자가 가운데에 오게 한다
                Text(
                    title, style = LottoType.TitleM.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold), color = LottoColor.Ink,
                    modifier = Modifier.padding(start = LottoSpace.XXL + LottoSpace.XXS),
                )
                Icon(painterResource(R.drawable.ic_chevron_down), "회차 고르기", Modifier.padding(start = LottoSpace.XXS).size(LottoSpace.XXL), tint = LottoColor.Mute)
            }
            Text(subtitle, style = LottoType.BodyS.copy(fontSize = LottoType.BodyS.fontSize * 0.97f), color = LottoColor.Mute)
        }
        RoundIconButton(R.drawable.ic_chevron_right, "다음 회차", onNext, size = LottoSize.RoundArrow, enabled = canNext, shape = LottoRadius.L)
    }
}

/** 판매점 카드. 고르면 테두리가 초록이 되고 [길찾기]가 나온다 */
@Composable
fun StoreCard(store: StoreGroup, selected: Boolean, onClick: () -> Unit, onDirections: () -> Unit, modifier: Modifier = Modifier) {
    val line by animateColorAsState(if (selected) LottoColor.Green else LottoColor.Line, tween(LottoMotion.FAST), label = "line")
    Column(
        modifier
            .fillMaxWidth()
            .clip(LottoRadius.XL)
            .background(LottoColor.White)
            .border(if (selected) 2.dp else 1.dp, line, LottoRadius.XL)
            .pressable(onClick = onClick)
            .padding(horizontal = LottoSpace.XL, vertical = LottoSpace.L),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LottoSpace.S)) {
            Text(store.name, style = LottoType.BodyStrong.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold), color = LottoColor.Ink, modifier = Modifier.weight(1f, fill = false))
            if (store.winCount > 1) SoftTag("1등 ${store.winCount}번", strong = true)
        }
        Text(store.address, style = LottoType.BodyS, color = LottoColor.Ink2, modifier = Modifier.padding(top = 5.dp))
        Row(Modifier.padding(top = 9.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            store.methodTags.forEach { SoftTag(it) }
        }
        AnimatedVisibility(selected, enter = fadeIn(tween(LottoMotion.NORMAL)) + expandVertically(tween(LottoMotion.NORMAL))) {
            LottoButton(
                "길찾기", onDirections, Modifier.fillMaxWidth().padding(top = LottoSpace.M), tone = ButtonTone.Soft,
                height = 52.dp, textStyle = LottoType.BodyLBold, icon = R.drawable.ic_navigation, shape = LottoRadius.M,
            )
        }
    }
}

/** 지도 위 「N곳」 묶음 동그라미 */
@Composable
fun ClusterBubble(count: Int) {
    Box(
        Modifier
            .shadow(4.dp, CircleShape)
            .size(48.dp)
            .clip(CircleShape)
            .background(LottoColor.White)
            .padding(3.dp)
            .clip(CircleShape)
            .background(LottoColor.Green),
        contentAlignment = Alignment.Center,
    ) {
        Text("${count}곳", style = LottoType.BodySBold.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold), color = LottoColor.White)
    }
}

/** 지도 위 판매점 핀(여러 번 나오면 숫자) */
@Composable
fun StorePin(winCount: Int, selected: Boolean, name: String?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (selected && name != null) {
            Text(
                name, style = LottoType.Caption, color = LottoColor.White, textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 4.dp).clip(LottoRadius.XS).background(LottoColor.Ink).padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
        val s = if (selected) 40.dp else 32.dp
        Box(Modifier.shadow(3.dp, CircleShape).size(s).clip(CircleShape).background(LottoColor.White).padding(3.dp).clip(CircleShape).background(LottoColor.Green), contentAlignment = Alignment.Center) {
            if (winCount > 1) Text("$winCount", style = LottoType.CaptionBold, color = LottoColor.White)
            else Box(Modifier.size(8.dp).clip(CircleShape).background(LottoColor.White))
        }
    }
}

/** 판매점 목록 자리의 안내(없음 · 실패) */
@Composable
fun NoticeBlock(title: String, detail: String?, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Column(modifier.fillMaxWidth().padding(vertical = 34.dp, horizontal = LottoSpace.SM), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = LottoType.BodyBold.copy(fontSize = LottoType.Headline.fontSize * 0.95f), color = LottoColor.Ink2, textAlign = TextAlign.Center)
        if (detail != null) Text(detail, style = LottoType.Body, color = LottoColor.Mute, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
        if (action != null) Box(Modifier.padding(top = LottoSpace.L)) { action() }
    }
}

/** 지도 오른쪽 위 [전국 보기] */
@Composable
fun MapFloatingButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.shadow(4.dp, LottoRadius.Pill).height(42.dp).clip(LottoRadius.Pill).background(LottoColor.White).pressable(onClick = onClick).padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = LottoType.BodySBold.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold), color = LottoColor.Ink) }
}

/** 불러오는 중 회색 카드 */
@Composable
fun LoadingCard(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(96.dp).clip(LottoRadius.XL).background(LottoColor.Paper))
}

