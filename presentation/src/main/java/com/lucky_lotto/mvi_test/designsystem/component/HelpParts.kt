package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

/** 위쪽 줄 오른쪽 물음표 — 키워드 칩과 같은 흰 바탕과 옅은 테두리(0040) */
@Composable
fun HelpButton(contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(LottoSize.IconButton)
            .clip(LottoRadius.Pill)
            .pressable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(LottoSize.HelpCircle).clip(LottoRadius.Pill).background(LottoColor.White).border(1.2.dp, LottoColor.Line, LottoRadius.Pill),
            contentAlignment = Alignment.Center,
        ) {
            Text("?", style = LottoType.TitleS.copy(fontWeight = FontWeight.ExtraBold), color = LottoColor.Green, modifier = Modifier.clearAndSetSemantics { })
        }
    }
}

/** 설명 창의 한 단계 */
data class HelpStep(val text: String, val example: String)

/** 설명 창 안의 순서와 예시(0040). [note] 는 맨 아래 가운데 글 */
@Composable
fun HelpSteps(steps: List<HelpStep>, note: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(top = LottoSpace.XXXL), verticalArrangement = Arrangement.spacedBy(LottoSpace.L)) {
        steps.forEachIndexed { i, s ->
            Row(horizontalArrangement = Arrangement.spacedBy(LottoSpace.M)) {
                Box(Modifier.size(LottoSize.StepCircle).clip(LottoRadius.Pill).background(LottoColor.Paper), contentAlignment = Alignment.Center) {
                    Text("${i + 1}", style = LottoType.BodyLBold, color = LottoColor.Green)
                }
                Column(Modifier.weight(1f)) {
                    Box(Modifier.heightIn(min = LottoSize.StepCircle), contentAlignment = Alignment.CenterStart) {
                        Text(s.text, style = LottoType.BodyStrong.copy(lineBreak = LineBreak.Heading), color = LottoColor.Ink)
                    }
                    Text(s.example, style = LottoType.BodyBold, color = LottoColor.GreenDeep)
                }
            }
        }
        Text(note, style = LottoType.Body, color = LottoColor.Mute, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = LottoSpace.XS))
    }
}
