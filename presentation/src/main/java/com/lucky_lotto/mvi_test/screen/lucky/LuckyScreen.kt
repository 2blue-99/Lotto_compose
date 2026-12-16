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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lucky_lotto.domain.lotto.RoundCalendar
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.ads.AdController
import com.lucky_lotto.mvi_test.ads.LocalAds
import com.lucky_lotto.mvi_test.designsystem.component.BottomPanel
import com.lucky_lotto.mvi_test.designsystem.component.ButtonTone
import com.lucky_lotto.mvi_test.designsystem.component.ChipGroupLabel
import com.lucky_lotto.mvi_test.designsystem.component.DialogButton
import com.lucky_lotto.mvi_test.designsystem.component.DrawMachine
import com.lucky_lotto.mvi_test.designsystem.component.HelpButton
import com.lucky_lotto.mvi_test.designsystem.component.HelpStep
import com.lucky_lotto.mvi_test.designsystem.component.HelpSteps
import com.lucky_lotto.mvi_test.designsystem.component.LottoDialog
import com.lucky_lotto.mvi_test.designsystem.component.KeywordChip
import com.lucky_lotto.mvi_test.designsystem.component.LocalToast
import com.lucky_lotto.mvi_test.designsystem.component.LottoButton
import com.lucky_lotto.mvi_test.designsystem.component.ResultNameTag
import com.lucky_lotto.mvi_test.designsystem.component.CopyShareRow
import com.lucky_lotto.mvi_test.designsystem.component.FloatingClovers
import com.lucky_lotto.mvi_test.designsystem.component.NoteField
import com.lucky_lotto.mvi_test.designsystem.component.NoteTape
import com.lucky_lotto.mvi_test.designsystem.component.moodBackground
import com.lucky_lotto.mvi_test.designsystem.component.LottoTopBar
import com.lucky_lotto.mvi_test.designsystem.component.ResultButtons
import com.lucky_lotto.mvi_test.designsystem.component.ResultSlip
import com.lucky_lotto.mvi_test.designsystem.component.ScrollToResult
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType
import com.lucky_lotto.mvi_test.util.Intents
import kotlinx.coroutines.delay

/** 추천 키워드와 앞에 붙는 작은 그림(0043) */
private fun suggestions() = listOf(
    "돼지꿈" to R.drawable.mood_pig,
    "가족 건강" to R.drawable.mood_heart,
    "우리 딸 생일" to R.drawable.mood_cake,
    "우리 아들 생일" to R.drawable.mood_gift,
    "행운 777" to R.drawable.mood_clover,
    "${RoundCalendar.wishYear()} 대박" to R.drawable.mood_star,
)

/** 추첨 원리 창(0040). 245,293 은 KeywordSeed 가 「우리 딸 생일」을 실제로 바꾼 값. 추첨 방식을 바꾸면 함께 고친다 */
private const val HOW_TITLE = "행운 추첨의 원리"
private val HowSteps = listOf(
    HelpStep("키워드를 숫자로 바꿉니다", "우리 딸 생일 → 245,293"),
    HelpStep("추첨하는 순간의 시간을 섞습니다", "245,293 + 오후 7시 22분 15초"),
    HelpStep("섞은 숫자로 랜덤한 번호를 뽑습니다", "4, 13, 22, 27, 36, 41"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LuckyScreen(onBack: () -> Unit, viewModel: LuckyViewModel = hiltViewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val recent by viewModel.recent.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val toast = LocalToast.current
    val ads = LocalAds.current
    val focus = LocalFocusManager.current
    val scroll = rememberScrollState()
    val suggested = remember { suggestions() }
    var showHow by rememberSaveable { mutableStateOf(false) }
    // 버튼을 누른 뒤 2초 동안은 다시 눌리지 않는다(draw.md 1절)
    var locked by remember { mutableStateOf(false) }
    LaunchedEffect(locked) { if (locked) { delay(2000); locked = false } }
    LaunchedEffect(ui.phase) { if (ui.phase == DrawPhase.Running) scroll.animateScrollTo(0) }
    ScrollToResult(ui.phase == DrawPhase.Done, scroll)

    fun start() {
        if (locked) return
        focus.clearFocus()
        if (!viewModel.canStart()) { toast.show("키워드를 입력해 주세요"); return }
        locked = true
        val go = { Intents.vibrate(context); viewModel.run() }
        ads?.showDrawAd(AdController.PLACE_LUCKY, go) ?: go()
    }

    val dock = rememberDockSpace()
    val idle = ui.phase == DrawPhase.Idle
    // 은은한 바탕과 클로버는 추첨 중에도 결과에서도 그대로 있다(0027)
    Box(Modifier.fillMaxSize().moodBackground().imePadding()) {
        Column(Modifier.fillMaxSize()) {
            LottoTopBar("행운 추첨", onBack) {
                HelpButton(HOW_TITLE, { focus.clearFocus(); viewModel.onHowOpen(); showHow = true })
            }
            Column(Modifier.weight(1f).verticalScroll(scroll), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    FloatingClovers(Modifier.matchParentSize())
                    DrawMachine(viewModel.drum, Modifier.padding(top = LottoSpace.XXS), onTap = viewModel::onDrumTap)
                }
                AnimatedContent(
                    targetState = idle,
                    transitionSpec = {
                        if (targetState) fadeIn(tween(LottoMotion.NORMAL)) togetherWith fadeOut(tween(LottoMotion.FAST))
                        else (fadeIn(tween(LottoMotion.NORMAL)) + slideInVertically(tween(LottoMotion.SLOW)) { it / 6 }) togetherWith fadeOut(tween(LottoMotion.FAST))
                    },
                    label = "setup",
                ) { writing ->
                    if (writing) {
                        Column(Modifier.fillMaxWidth().padding(start = LottoSpace.XXL, end = LottoSpace.XXL, top = LottoSpace.Huge)) {
                            Text("행운의 키워드를 넣어주세요", style = LottoType.TitleL, color = LottoColor.Ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Box(Modifier.fillMaxWidth().padding(top = LottoSpace.Huge, start = LottoSpace.XS, end = LottoSpace.XS)) {
                                NoteField(ui.input, viewModel::onInput, "여기에 적어 주세요", dock, onDone = { focus.clearFocus() })
                                NoteTape(Modifier.align(Alignment.TopCenter))
                            }
                            ChipGroupLabel("추천", Modifier.padding(top = LottoSpace.XS))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(LottoSpace.XS), verticalArrangement = Arrangement.spacedBy(LottoSpace.XS)) {
                                suggested.forEach { (text, icon) -> KeywordChip(text, { viewModel.onSuggestChip(text) }, icon = icon, selected = ui.input == text) }
                            }
                            // 추천에 있는 말은 최근에 다시 보여 주지 않는다. 그래서 초록색 칩은 늘 하나다(0043)
                            val r = recent.orEmpty().filter { k -> suggested.none { it.first == k.title } }
                            if (r.isNotEmpty()) ChipGroupLabel("최근")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(LottoSpace.XS), verticalArrangement = Arrangement.spacedBy(LottoSpace.XS)) {
                                r.forEach { k -> KeywordChip(k.title, { viewModel.onRecentChip(k) }, selected = ui.input == k.title, onRemove = { viewModel.deleteRecent(k) }) }
                            }
                        }
                    } else {
                        Column(Modifier.fillMaxWidth().padding(horizontal = LottoSpace.L)) {
                            ResultNameTag("넣은 키워드", ui.drawnKeyword, Modifier.padding(top = LottoSpace.L, bottom = LottoSpace.M))
                            ResultSlip(ui.rows, cut = LottoColor.MoodMiddle)
                            CopyShareRow(
                                visible = ui.phase == DrawPhase.Done,
                                tone = ButtonTone.Outline,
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

        LottoDialog(
            visible = showHow,
            title = HOW_TITLE,
            message = null,
            buttons = listOf(DialogButton("확인", ButtonTone.Primary) { showHow = false }),
            onDismiss = { showHow = false },
            extra = { HelpSteps(HowSteps, "같은 키워드를 넣어도\n추첨할 때마다 번호가 달라집니다") },
        )
    }
}
