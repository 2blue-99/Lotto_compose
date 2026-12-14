package com.lucky_lotto.mvi_test.screen.lucky

import com.lucky_lotto.mvi_test.designsystem.component.DockSpacer
import com.lucky_lotto.mvi_test.designsystem.component.measureDock
import com.lucky_lotto.mvi_test.designsystem.component.rememberDockSpace
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.ads.AdController
import com.lucky_lotto.mvi_test.ads.LocalAds
import com.lucky_lotto.mvi_test.designsystem.component.BottomPanel
import com.lucky_lotto.mvi_test.designsystem.component.ButtonTone
import com.lucky_lotto.mvi_test.designsystem.component.ChipGroupLabel
import com.lucky_lotto.mvi_test.designsystem.component.DrawMachine
import com.lucky_lotto.mvi_test.designsystem.component.KeywordChip
import com.lucky_lotto.mvi_test.designsystem.component.LocalToast
import com.lucky_lotto.mvi_test.designsystem.component.LottoButton
import com.lucky_lotto.mvi_test.designsystem.component.ResultNameTag
import com.lucky_lotto.mvi_test.designsystem.component.CopyShareRow
import com.lucky_lotto.mvi_test.designsystem.component.LottoTextField
import com.lucky_lotto.mvi_test.designsystem.component.LottoTopBar
import com.lucky_lotto.mvi_test.designsystem.component.ResultButtons
import com.lucky_lotto.mvi_test.designsystem.component.ResultSlip
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType
import com.lucky_lotto.mvi_test.util.Intents
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LuckyScreen(onBack: () -> Unit, viewModel: LuckyViewModel = hiltViewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val recent by viewModel.recent.collectAsStateWithLifecycle()
    val suggest = stringArrayResource(R.array.keyword_list)
    val context = LocalContext.current
    val toast = LocalToast.current
    val ads = LocalAds.current
    val focus = LocalFocusManager.current
    val scroll = rememberScrollState()
    // 버튼을 누른 뒤 2초 동안은 다시 눌리지 않는다(draw.md 1절)
    var locked by remember { mutableStateOf(false) }
    LaunchedEffect(locked) { if (locked) { delay(2000); locked = false } }
    LaunchedEffect(ui.phase) { if (ui.phase == DrawPhase.Running) scroll.animateScrollTo(0) }

    fun start() {
        if (locked) return
        focus.clearFocus()
        if (!viewModel.canStart()) { toast.show("키워드를 입력해 주세요"); return }
        locked = true
        val go = { Intents.vibrate(context); viewModel.run() }
        ads?.showDrawAd(AdController.PLACE_LUCKY, go) ?: go()
    }

    val dock = rememberDockSpace()
    Box(Modifier.fillMaxSize().background(LottoColor.White).imePadding()) {
        Column(Modifier.fillMaxSize()) {
            LottoTopBar("행운 추첨", onBack, background = LottoColor.White)
            Column(Modifier.weight(1f).verticalScroll(scroll), horizontalAlignment = Alignment.CenterHorizontally) {
                DrawMachine(viewModel.drum, Modifier.padding(top = LottoSpace.XXS), onTap = viewModel::onDrumTap)
                AnimatedContent(
                    targetState = ui.phase == DrawPhase.Idle,
                    transitionSpec = {
                        if (targetState) fadeIn(tween(LottoMotion.NORMAL)) togetherWith fadeOut(tween(LottoMotion.FAST))
                        else (fadeIn(tween(LottoMotion.NORMAL)) + slideInVertically(tween(LottoMotion.SLOW)) { it / 6 }) togetherWith fadeOut(tween(LottoMotion.FAST))
                    },
                    label = "setup",
                ) { idle ->
                    if (idle) {
                        Column(Modifier.fillMaxWidth().padding(start = LottoSpace.XL, end = LottoSpace.XL, top = LottoSpace.XS)) {
                            LottoTextField(ui.input, viewModel::onInput, "이름, 생일, 좋아하는 말", Modifier.padding(top = LottoSpace.ML), onDone = { focus.clearFocus() }, label = "행운의 키워드를 적어 주세요")
                            ChipGroupLabel("최근")
                            val r = recent.orEmpty()
                            if (r.isEmpty()) Text("아직 없음", style = LottoType.BodyS, color = LottoColor.Faint, modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                r.forEach { k -> KeywordChip(k.title, { viewModel.onRecentChip(k) }, onRemove = { viewModel.deleteRecent(k) }) }
                            }
                            ChipGroupLabel("추천")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                suggest.forEach { s -> KeywordChip(s, { viewModel.onSuggestChip(s) }) }
                            }
                        }
                    } else {
                        Column(Modifier.fillMaxWidth().padding(horizontal = LottoSpace.L)) {
                            ResultNameTag("넣은 키워드", ui.drawnKeyword, Modifier.padding(top = LottoSpace.L, bottom = LottoSpace.M))
                            ResultSlip(ui.rows, cut = LottoColor.White)
                            CopyShareRow(
                                visible = ui.phase == DrawPhase.Done,
                                onCopy = {
                                    viewModel.logCopy()
                                    if (Intents.copy(context, viewModel.shareText(context.packageName))) toast.show("번호를 복사했습니다", check = true)
                                },
                                onShare = { viewModel.logShare(); Intents.share(context, viewModel.shareText(context.packageName)) },
                            )
                        }
                    }
                }
                DockSpacer(dock)
            }
        }
        BottomPanel(Modifier.align(Alignment.BottomCenter).measureDock(dock)) {
            AnimatedContent(ui.phase, transitionSpec = { fadeIn(tween(LottoMotion.FAST)) togetherWith fadeOut(tween(LottoMotion.FAST)) }, label = "cta") { phase ->
                when (phase) {
                    DrawPhase.Idle -> LottoButton("추첨 시작", ::start, Modifier.fillMaxWidth(), enabled = ui.input.isNotBlank(), elevated = true)
                    DrawPhase.Running -> LottoButton("건너뛰기", viewModel::skip, Modifier.fillMaxWidth(), tone = ButtonTone.Sub)
                    DrawPhase.Done -> ResultButtons(ui.saved, viewModel::again, {
                        if (!ui.saved) { viewModel.save(); toast.show("추첨 기록에 저장했습니다", check = true) }
                    })
                }
            }
        }
    }
}

