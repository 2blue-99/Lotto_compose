package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

/** 1~45 번호판(한 줄 9개). 넣을 번호 = 공, 뺄 번호 = 줄 그은 숫자 */
@Composable
fun NumberPad(include: Set<Int>, exclude: Set<Int>, onClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in 0 until 5) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                for (col in 0 until 9) {
                    val n = row * 9 + col + 1
                    Box(Modifier.size(36.dp).clip(CircleShape).pressable { onClick(n) }, contentAlignment = Alignment.Center) {
                        when (n) {
                            in include -> LottoBall(n, LottoSize.BallPad + 2.dp)
                            in exclude -> Box(
                                Modifier.size(LottoSize.BallPad + 2.dp).clip(CircleShape).background(LottoColor.White).border(1.5.dp, LottoColor.Line, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) { Text("$n", style = LottoType.CaptionBold.copy(textDecoration = TextDecoration.LineThrough), color = LottoColor.Disabled) }
                            else -> Box(Modifier.size(LottoSize.BallPad + 2.dp).clip(CircleShape).background(LottoColor.Paper), contentAlignment = Alignment.Center) {
                                Text("$n", style = LottoType.CaptionBold, color = LottoColor.Ink2)
                            }
                        }
                    }
                }
            }
        }
    }
}
