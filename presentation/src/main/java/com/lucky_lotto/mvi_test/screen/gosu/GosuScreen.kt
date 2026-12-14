package com.lucky_lotto.mvi_test.screen.gosu

import com.lucky_lotto.domain.lotto.AcLevel
import com.lucky_lotto.mvi_test.designsystem.component.DockSpacer
import com.lucky_lotto.mvi_test.designsystem.component.measureDock
import com.lucky_lotto.mvi_test.designsystem.component.rememberDockSpace
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Value
import com.lucky_lotto.domain.lotto.GosuCondition
import com.lucky_lotto.domain.lotto.SumRange
import com.lucky_lotto.domain.type.RangeType
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.ads.AdController
import com.lucky_lotto.mvi_test.ads.LocalAds
import com.lucky_lotto.mvi_test.designsystem.component.BottomPanel
import com.lucky_lotto.mvi_test.designsystem.component.ButtonTone
import com.lucky_lotto.mvi_test.designsystem.component.CollapsibleBox
import com.lucky_lotto.mvi_test.designsystem.component.ConditionDock
import com.lucky_lotto.mvi_test.designsystem.component.DialogButton
import com.lucky_lotto.mvi_test.designsystem.component.LocalToast
import com.lucky_lotto.mvi_test.designsystem.component.LottoButton
import com.lucky_lotto.mvi_test.designsystem.component.LottoDialog
import com.lucky_lotto.mvi_test.designsystem.component.CopyShareRow
import com.lucky_lotto.mvi_test.designsystem.component.LottoTopBar
import com.lucky_lotto.mvi_test.designsystem.component.NumberBarChart
import com.lucky_lotto.mvi_test.designsystem.component.NumberPad
import com.lucky_lotto.mvi_test.designsystem.component.OptionChipRow
import com.lucky_lotto.mvi_test.designsystem.component.PillTabs
import com.lucky_lotto.mvi_test.designsystem.component.ResultButtons
import com.lucky_lotto.mvi_test.designsystem.component.ResultSlip
import com.lucky_lotto.mvi_test.designsystem.component.ScrollToResult
import com.lucky_lotto.mvi_test.designsystem.component.SectionBox
import com.lucky_lotto.mvi_test.designsystem.component.SegmentTabs
import com.lucky_lotto.mvi_test.designsystem.component.TopNumberRow
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.screen.lucky.DrawPhase
import com.lucky_lotto.mvi_test.util.Intents
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val BADGE = "1등 최다"

@Composable
fun GosuScreen(onBack: () -> Unit, viewModel: GosuViewModel = hiltViewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val toast = LocalToast.current
    val ads = LocalAds.current
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var locked by remember { mutableStateOf(false) }
    LaunchedEffect(locked) { if (locked) { delay(2000); locked = false } }
    ScrollToResult(ui.phase == DrawPhase.Done, scroll)

    val c = ui.condition
    val counts = ui.counts
    val top6 = remember(counts) { counts?.top6().orEmpty() }

    fun start() {
        if (locked || !viewModel.precheck()) return
        locked = true
        val go = {
            Intents.vibrate(context)
            scope.launch { scroll.animateScrollTo(0) }
            viewModel.run()
        }
        ads?.showDrawAd(AdController.PLACE_GOSU, go) ?: go()
    }

    fun barColor(n: Int): Color = when {
        n in ui.hit -> LottoColor.Green
        ui.showResult -> if (n in top6 || n in ui.drawnCondition.include) LottoColor.ball(n) else LottoColor.BarOff
        n in c.exclude -> LottoColor.BarExcluded
        n in top6 || n in c.include -> LottoColor.ball(n)
        else -> LottoColor.BarOff
    }

    val dock = rememberDockSpace()
    Box(Modifier.fillMaxSize().background(LottoColor.Paper)) {
        Column(Modifier.fillMaxSize()) {
            LottoTopBar("고수 추첨", onBack, background = LottoColor.Paper)
            Column(
                Modifier.weight(1f).verticalScroll(scroll).padding(horizontal = LottoSpace.ML),
                verticalArrangement = Arrangement.spacedBy(LottoSpace.M),
            ) {
                SectionBox(
                    "많이 나온 번호",
                    Modifier.padding(top = 6.dp),
                    trailing = counts?.let { "${if (ui.period == RangeType.ALL) "" else "최근 "}${ui.period.monthText} · ${it.roundCount}회" },
                ) {
                    SegmentTabs(RangeType.entries, ui.period, { it.monthText }, viewModel::selectPeriod, Modifier.padding(bottom = LottoSpace.XL))
                    NumberBarChart(
                        counts = counts?.counts ?: List(45) { 0 },
                        barColor = ::barColor,
                        showDot = { it in (if (ui.showResult) ui.drawnCondition.include else c.include) },
                        waveSeconds = ui.wave,
                        // 기간을 바꾸면 막대가 바닥에서 다시 올라온다
                        growKey = ui.period,
                    )
                    if (!ui.showResult && counts != null) {
                        TopNumberRow(top6, counts::countOf, c.include, { viewModel.toggleInclude(it, Value.TOP) })
                    }
                }

                AnimatedContent(
                    targetState = ui.showResult,
                    transitionSpec = {
                        if (targetState) (fadeIn(tween(LottoMotion.NORMAL)) + slideInVertically(tween(LottoMotion.SLOW)) { it / 8 }) togetherWith fadeOut(tween(LottoMotion.FAST))
                        else fadeIn(tween(LottoMotion.NORMAL)) togetherWith fadeOut(tween(LottoMotion.FAST))
                    },
                    label = "body",
                ) { result ->
                    if (result) {
                        Column {
                            ResultSlip(ui.rows, cut = LottoColor.Paper, tags = ui.drawnCondition.chips().map { it.shortText })
                            CopyShareRow(
                                visible = ui.phase == DrawPhase.Done,
                                onCopy = {
                                    viewModel.logCopy()
                                    if (Intents.copy(context, viewModel.shareText(context.packageName))) toast.show("번호를 복사했습니다", check = true)
                                },
                                onShare = { viewModel.logShare(); Intents.share(context, viewModel.shareText(context.packageName)) },
                                tone = ButtonTone.Outline,
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(LottoSpace.M)) {
                            val padSummary = listOfNotNull(
                                c.include.takeIf { it.isNotEmpty() }?.let { "${it.size}개 ${GosuCondition.NAME_INCLUDE}" },
                                c.exclude.takeIf { it.isNotEmpty() }?.let { "${it.size}개 ${GosuCondition.NAME_EXCLUDE}" },
                            ).joinToString(" · ").ifEmpty { null }
                            CollapsibleBox("번호 직접 고르기", padSummary, ui.padOpen, viewModel::togglePad) {
                                PillTabs(PadMode.entries, ui.padMode, { if (it == PadMode.Include) "넣을 번호" else "뺄 번호" }, viewModel::setPadMode, Modifier.padding(bottom = LottoSpace.ML))
                                NumberPad(c.include, c.exclude, viewModel::onPad)
                            }
                            SectionBox(GosuCondition.NAME_ODD_EVEN) {
                                OptionChipRow(GosuCondition.ODD_OPTIONS, { "$it:${6 - it}" }, { c.oddCount == it }, viewModel::setOdd, { if (it == ui.top.oddCount) BADGE else null })
                            }
                            SectionBox(GosuCondition.NAME_HIGH_LOW) {
                                OptionChipRow(GosuCondition.HIGH_OPTIONS, { "$it:${6 - it}" }, { c.highCount == it }, viewModel::setHigh, { if (it == ui.top.highCount) BADGE else null })
                            }
                            SectionBox(GosuCondition.NAME_SUM) {
                                OptionChipRow(SumRange.entries, { it.label }, { c.sumRange == it }, viewModel::setSum, { if (it == ui.top.sumRange) BADGE else null })
                            }
                            SectionBox(GosuCondition.NAME_SPREAD) {
                                OptionChipRow(AcLevel.entries, { it.label }, { c.acLevel == it }, viewModel::setAc)
                            }
                            SectionBox(GosuCondition.NAME_CONSECUTIVE) {
                                OptionChipRow(GosuCondition.CONSECUTIVE_OPTIONS, { GosuCondition.consecutiveLabel(it) }, { c.consecutiveMax == it }, viewModel::setConsecutive)
                            }
                        }
                    }
                }
                // 아래 판이 덮어도 마지막 상자까지 올라오게
                DockSpacer(dock)
            }
        }

        Box(Modifier.align(Alignment.BottomCenter).measureDock(dock)) {
            AnimatedContent(ui.phase, transitionSpec = { fadeIn(tween(LottoMotion.FAST)) togetherWith fadeOut(tween(LottoMotion.FAST)) using SizeTransform(clip = false) }, label = "dock") { phase ->
                when (phase) {
                    DrawPhase.Idle -> ConditionDock(c.chips(), viewModel::removeChip, viewModel::resetAll) {
                        LottoButton("추첨 시작", ::start, Modifier.fillMaxWidth(), elevated = true)
                    }
                    DrawPhase.Running -> BottomPanel { LottoButton("건너뛰기", viewModel::skip, Modifier.fillMaxWidth(), tone = ButtonTone.Sub) }
                    DrawPhase.Done -> BottomPanel {
                        ResultButtons(ui.saved, viewModel::again, {
                            if (!ui.saved) { viewModel.save(); toast.show("추첨 기록에 저장했습니다", check = true) }
                        })
                    }
                }
            }
        }

        LottoDialog(
            visible = ui.notice != null,
            title = if (ui.notice == GosuNotice.NotFound) "맞는 번호를 찾지 못했습니다" else "이 조건으로는 번호를 만들 수 없습니다",
            message = if (ui.notice == GosuNotice.NotFound) "조건을 조금 넓혀 다시 추첨해 주세요." else "조건을 조금 넓혀 주세요.",
            buttons = listOf(DialogButton("확인", ButtonTone.Primary) { viewModel.dismissNotice() }),
            onDismiss = { viewModel.dismissNotice() },
            icon = R.drawable.ic_info,
        )
    }
}
