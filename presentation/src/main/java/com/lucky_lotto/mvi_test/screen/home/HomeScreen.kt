package com.lucky_lotto.mvi_test.screen.home

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Param
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Value
import com.lucky_lotto.domain.lotto.DrawKind
import com.lucky_lotto.domain.lotto.DrawRecord
import com.lucky_lotto.domain.lotto.Round
import com.lucky_lotto.domain.lotto.TextFormat
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.ads.LocalAds
import com.lucky_lotto.mvi_test.app.Routes
import com.lucky_lotto.mvi_test.designsystem.component.BrandBar
import com.lucky_lotto.mvi_test.designsystem.component.ButtonTone
import com.lucky_lotto.mvi_test.designsystem.component.DialogButton
import com.lucky_lotto.mvi_test.designsystem.component.EmptyRecordSlip
import com.lucky_lotto.mvi_test.designsystem.component.HomeTile
import com.lucky_lotto.mvi_test.designsystem.component.LocalToast
import com.lucky_lotto.mvi_test.designsystem.component.LottoButton
import com.lucky_lotto.mvi_test.designsystem.component.LottoDialog
import com.lucky_lotto.mvi_test.designsystem.component.MiniRoundStrip
import com.lucky_lotto.mvi_test.designsystem.component.RecordSlip
import com.lucky_lotto.mvi_test.designsystem.component.RoundListSheet
import com.lucky_lotto.mvi_test.designsystem.component.RoundTicketCard
import com.lucky_lotto.mvi_test.designsystem.component.pressable
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType
import com.lucky_lotto.mvi_test.util.Intents
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun HomeScreen(onOpen: (String) -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val rounds by viewModel.rounds.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val updating by viewModel.updating.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val ads = LocalAds.current
    val toast = LocalToast.current
    val scope = rememberCoroutineScope()

    // 최신 회차를 받는 중이면 맨 끝에 「불러오는 중」 카드를 하나 둔다(motion.md)
    val list = rounds.orEmpty()
    val waiting = rounds == null || (updating && (list.lastOrNull()?.no ?: 0) < viewModel.latestNo)
    val pageCount = list.size + if (waiting) 1 else 0
    val pager = rememberPagerState(initialPage = (pageCount - 1).coerceAtLeast(0)) { pageCount }
    // 사용자가 다른 회차로 넘기기 전까지는 늘 마지막(최신) 카드에 있는다.
    // 처음에는 회차를 읽기 전이라 카드가 1장뿐이어서, 장 수가 바뀔 때마다 끝으로 옮긴다.
    var followLatest by rememberSaveable { mutableStateOf(true) }
    // 처음 들어왔을 때 한 번: 직전 회차에 놓았다가 최신 회차로 넘겨 보여 준다(옆으로 넘길 수 있다는 걸 알린다)
    var introDone by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(pageCount, waiting) {
        if (pageCount <= 0 || !followLatest) return@LaunchedEffect
        if (!introDone && !waiting && pageCount >= 2) {
            introDone = true
            pager.scrollToPage(pageCount - 2)
            kotlinx.coroutines.delay(LottoMotion.SLOW.toLong())
            pager.animateScrollToPage(pageCount - 1, animationSpec = tween(LottoMotion.SLOW, easing = LottoMotion.Standard))
        } else {
            pager.scrollToPage(pageCount - 1)
        }
    }
    // 손가락으로 넘겼을 때만: 넘긴 기록을 남기고, 끝 카드인지 다시 정한다
    var dragged by remember { mutableStateOf(false) }
    LaunchedEffect(pager) {
        pager.interactionSource.interactions.collect {
            if (it is androidx.compose.foundation.interaction.DragInteraction.Start) dragged = true
        }
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.distinctUntilChanged().collect { page ->
            if (dragged) {
                dragged = false
                followLatest = page == pager.pageCount - 1
                viewModel.log(AnalyticsEvent.HOME_ROUND_SWIPE)
            }
        }
    }
    val current: Round? = list.getOrNull(pager.currentPage)

    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    var toDelete by remember { mutableStateOf<DrawRecord?>(null) }
    var showRoundList by remember { mutableStateOf(false) }
    var askExit by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val density = LocalDensity.current
    // 0 = 맨 위, 1 = 회차 카드가 다 사라짐
    val collapse by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else with(density) { (listState.firstVisibleItemScrollOffset / 235.dp.toPx()).coerceIn(0f, 1f) }
        }
    }
    val miniVisible by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 ||
                with(density) { listState.firstVisibleItemScrollOffset > 185.dp.toPx() }
        }
    }

    BackHandler(enabled = !askExit && toDelete == null && !showRoundList) { askExit = true }

    Box(Modifier.fillMaxSize().background(LottoColor.Desk)) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.background(LottoColor.Stage)) {
                BrandBar(
                    onQr = { viewModel.log(AnalyticsEvent.HOME_QR_CLICK); onOpen(Routes.QR) },
                    onSettings = { viewModel.log(AnalyticsEvent.HOME_SETTINGS_CLICK); onOpen(Routes.SETTINGS) },
                )
            }
            Box(Modifier.weight(1f)) {
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 30.dp)) {
                    item(key = "stage") {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(LottoColor.Stage)
                                .padding(top = 6.dp, bottom = 40.dp)
                                .graphicsLayer {
                                    alpha = 1f - collapse
                                    val s = 1f - 0.06f * collapse
                                    scaleX = s; scaleY = s
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            HorizontalPager(
                                state = pager,
                                contentPadding = PaddingValues(horizontal = 36.dp),
                                pageSpacing = 4.dp,
                                modifier = Modifier.fillMaxWidth(),
                            ) { page ->
                                val offset = ((pager.currentPage - page) + pager.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                                val r = list.getOrNull(page)
                                RoundTicketCard(
                                    round = r,
                                    isLatest = r != null && r.no >= viewModel.latestNo,
                                    onClick = {
                                        // 불러오는 중에는 목록을 열지 않는다(0009)
                                        if (r != null && list.isNotEmpty()) {
                                            viewModel.log(AnalyticsEvent.HOME_ROUND_LIST_OPEN)
                                            showRoundList = true
                                        }
                                    },
                                    modifier = Modifier
                                        .padding(top = 4.dp, bottom = 14.dp)
                                        .graphicsLayer {
                                            val s = lerp(1f, 0.92f, offset)
                                            scaleX = s; scaleY = s
                                            // 투명하게 하지 않는다: 투명하면 그림자가 네모 틀에 잘리거나 카드 안으로 비쳐 네모가 보인다(0019)
                                        },
                                )
                            }
                        }
                    }
                    item(key = "tiles") {
                        Column(
                            Modifier
                                .offset(y = (-28).dp)
                                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                                .background(LottoColor.Desk)
                                .padding(start = LottoSpace.L, end = LottoSpace.L, top = LottoSpace.XXXL),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(LottoSpace.S)) {
                                HomeTile("행운 추첨", R.drawable.art_drum, {
                                    viewModel.log(AnalyticsEvent.HOME_LUCKY_CLICK, mapOf(Param.FROM to Value.TILE)); onOpen(Routes.LUCKY)
                                }, Modifier.weight(1f))
                                HomeTile("고수 추첨", R.drawable.art_stat, {
                                    viewModel.log(AnalyticsEvent.HOME_GOSU_CLICK, mapOf(Param.FROM to Value.TILE)); onOpen(Routes.GOSU)
                                }, Modifier.weight(1f))
                                HomeTile("1등 지도", R.drawable.art_map, {
                                    viewModel.log(AnalyticsEvent.HOME_MAP_CLICK); onOpen(Routes.MAP)
                                }, Modifier.weight(1f))
                            }
                            Text("추첨 기록", style = LottoType.Headline, color = LottoColor.Ink, modifier = Modifier.padding(start = 6.dp, top = 28.dp, bottom = LottoSpace.M))
                        }
                    }
                    val recs = records
                    if (recs != null && recs.isEmpty()) {
                        item(key = "empty") {
                            Column(Modifier.offset(y = (-28).dp).padding(horizontal = LottoSpace.L)) {
                                EmptyRecordSlip()
                                Row(Modifier.padding(top = LottoSpace.M), horizontalArrangement = Arrangement.spacedBy(LottoSpace.S)) {
                                    LottoButton("행운 추첨", {
                                        viewModel.log(AnalyticsEvent.HOME_LUCKY_CLICK, mapOf(Param.FROM to Value.EMPTY)); onOpen(Routes.LUCKY)
                                    }, Modifier.weight(1f), tone = ButtonTone.Outline, height = LottoSize.Button, textStyle = LottoType.BodyLBold, shape = LottoRadius.M)
                                    LottoButton("고수 추첨", {
                                        viewModel.log(AnalyticsEvent.HOME_GOSU_CLICK, mapOf(Param.FROM to Value.EMPTY)); onOpen(Routes.GOSU)
                                    }, Modifier.weight(1f), tone = ButtonTone.Outline, height = LottoSize.Button, textStyle = LottoType.BodyLBold, shape = LottoRadius.M)
                                }
                            }
                        }
                    }
                    items(recs.orEmpty(), key = { it.savedAt }) { rec ->
                        val open = expanded == rec.savedAt
                        RecordSlip(
                            art = if (rec.kind == DrawKind.LUCKY) R.drawable.art_drum else R.drawable.art_stat,
                            artLabel = if (rec.kind == DrawKind.LUCKY) "행운 추첨" else "고수 추첨",
                            title = rec.title,
                            tags = rec.tags,
                            noCondition = rec.noCondition,
                            date = rec.shortDate,
                            games = rec.games,
                            expanded = open,
                            onClick = {
                                if (!open) viewModel.log(AnalyticsEvent.RECORD_EXPAND, rec)
                                expanded = if (open) null else rec.savedAt
                            },
                            onCopy = {
                                viewModel.log(AnalyticsEvent.RECORD_COPY, rec)
                                if (Intents.copy(context, TextFormat.shareText(rec.kind, rec.label, rec.games, context.packageName))) toast.show("번호를 복사했습니다", check = true)
                            },
                            onShare = {
                                viewModel.log(AnalyticsEvent.RECORD_SHARE, rec)
                                Intents.share(context, TextFormat.shareText(rec.kind, rec.label, rec.games, context.packageName))
                            },
                            onDelete = { viewModel.log(AnalyticsEvent.RECORD_DELETE_CLICK, rec); toDelete = rec },
                            modifier = Modifier
                                .animateItem()
                                .offset(y = (-28).dp)
                                .padding(horizontal = LottoSpace.L, vertical = 7.dp),
                        )
                    }
                }

                // 다 올렸을 때 위에 남는 한 줄. 누르면 맨 위로
                androidx.compose.animation.AnimatedVisibility(visible = miniVisible && current != null, modifier = Modifier, enter = fadeIn(tween(200)), exit = fadeOut(tween(200))) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(6.dp, RoundedCornerShape(0.dp), ambientColor = LottoColor.GreenShadow, spotColor = LottoColor.GreenShadow)
                            .background(LottoColor.Stage)
                            .pressable {
                                viewModel.log(AnalyticsEvent.HOME_MINI_STRIP_CLICK)
                                scope.launch { listState.animateScrollToItem(0) }
                            }
                            .padding(horizontal = LottoSpace.XXXL),
                        contentAlignment = Alignment.CenterStart,
                    ) { current?.let { MiniRoundStrip(it) } }
                }
            }
            Spacer(Modifier.navigationBarsPadding())
        }

        RoundListSheet(
            visible = showRoundList,
            rounds = list,
            current = current?.no,
            onSelect = { no ->
                showRoundList = false
                viewModel.log(AnalyticsEvent.HOME_ROUND_SELECT)
                val idx = list.indexOfFirst { it.no == no }
                if (idx >= 0) {
                    followLatest = idx == list.lastIndex
                    scope.launch { pager.animateScrollToPage(idx) }
                }
            },
            onDismiss = { showRoundList = false },
        )

        LottoDialog(
            visible = toDelete != null,
            title = "이 기록을 지울까요?",
            message = "지운 기록은 되돌릴 수 없습니다.",
            icon = R.drawable.ic_trash,
            iconTint = LottoColor.Danger,
            buttons = listOf(
                DialogButton("취소", ButtonTone.Sub) { toDelete?.let { viewModel.log(AnalyticsEvent.RECORD_DELETE_CANCEL, it) }; toDelete = null },
                DialogButton("지우기", ButtonTone.Danger) {
                    toDelete?.let { if (expanded == it.savedAt) expanded = null; viewModel.delete(it) }
                    toDelete = null
                },
            ),
            onDismiss = { toDelete?.let { viewModel.log(AnalyticsEvent.RECORD_DELETE_CANCEL, it) }; toDelete = null },
        )

        LottoDialog(
            visible = askExit,
            title = "종료하시겠습니까?",
            message = null,
            buttons = listOf(
                DialogButton("아니오", ButtonTone.Sub) { askExit = false },
                DialogButton("네", ButtonTone.Primary) {
                    askExit = false
                    val activity = context as? Activity
                    ads?.showExitAd { activity?.finish() } ?: activity?.finish()
                },
            ),
            onDismiss = { askExit = false },
        )
    }
}

