package com.lucky_lotto.mvi_test.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType

/** 결과 위 이름표: 작은 「넣은 키워드」 + 큰 「2025 대박」. 조사가 붙지 않게 따로 쓴다(0020) */
@Composable
fun ResultNameTag(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = LottoType.Caption, color = LottoColor.Mute)
        Text(value, style = LottoType.TitleM, color = LottoColor.Ink, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 2.dp))
    }
}

/** 결과 용지 바로 아래 [복사하기] [공유하기]. 결과가 다 나오면 펼쳐진다(0020) */
@Composable
fun CopyShareRow(
    visible: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
    /** 회색 바탕 화면(고수 추첨)에서는 [ButtonTone.Outline]으로 흰 단추를 쓴다 */
    tone: ButtonTone = ButtonTone.Sub,
) {
    AnimatedVisibility(
        visible, modifier,
        enter = expandVertically(tween(LottoMotion.NORMAL, easing = LottoMotion.Standard), expandFrom = Alignment.Top) + fadeIn(tween(LottoMotion.NORMAL)),
        exit = shrinkVertically(tween(LottoMotion.FAST), shrinkTowards = Alignment.Top) + fadeOut(tween(LottoMotion.FAST)),
    ) {
        Row(Modifier.fillMaxWidth().padding(top = LottoSpace.SM), horizontalArrangement = Arrangement.spacedBy(LottoSpace.S)) {
            ActionTextButton("복사하기", R.drawable.ic_copy, onCopy, tone, Modifier.weight(1f))
            ActionTextButton("공유하기", R.drawable.ic_share, onShare, tone, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ActionTextButton(text: String, @DrawableRes icon: Int, onClick: () -> Unit, tone: ButtonTone, modifier: Modifier) {
    LottoButton(text, onClick, modifier, tone = tone, height = LottoSize.Button, textStyle = LottoType.BodyLBold, shape = LottoRadius.M, icon = icon)
}
