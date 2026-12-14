package com.lucky_lotto.mvi_test.screen.map

import android.content.pm.PackageManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.clustering.ClusterItem
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.clustering.Clustering
import com.google.maps.android.compose.rememberCameraPositionState
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Value
import com.lucky_lotto.domain.lotto.StoreGroup
import com.lucky_lotto.mvi_test.designsystem.component.ButtonTone
import com.lucky_lotto.mvi_test.designsystem.component.ClusterBubble
import com.lucky_lotto.mvi_test.designsystem.component.LoadingCard
import com.lucky_lotto.mvi_test.designsystem.component.LottoButton
import com.lucky_lotto.mvi_test.designsystem.component.LottoTopBar
import com.lucky_lotto.mvi_test.designsystem.component.MapFloatingButton
import com.lucky_lotto.mvi_test.designsystem.component.NoticeBlock
import com.lucky_lotto.mvi_test.designsystem.component.RoundListSheet
import com.lucky_lotto.mvi_test.designsystem.component.RoundStepper
import com.lucky_lotto.mvi_test.designsystem.component.StoreCard
import com.lucky_lotto.mvi_test.designsystem.component.StorePin
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType
import com.lucky_lotto.mvi_test.util.Intents
import kotlin.math.log2
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 제주도부터 강원도 북쪽까지 다 보이는 자리. 지도가 [LottoSize.Map]보다 낮으면 그만큼 멀리서 본다(0035) */
private val KOREA_CENTER = LatLng(35.9, 127.75)
private const val KOREA_ZOOM = 6f

private fun koreaAt(height: Dp) = CameraPosition.fromLatLngZoom(KOREA_CENTER, KOREA_ZOOM + log2(height / LottoSize.Map))

/** 화면이 짧은 폰에서도 목록이 보이도록 지도가 차지하는 최대 비율 */
private const val MAP_MAX_RATIO = 0.4f

private class StoreItem(val key: String, val group: StoreGroup) : ClusterItem {
    override fun getPosition() = LatLng(group.lat, group.lng)
    override fun getTitle() = group.name
    override fun getSnippet(): String? = null
    override fun getZIndex(): Float = 0f
}

private val StoreGroup.key get() = "$name|$address"

@Composable
fun WinnerMapScreen(onBack: () -> Unit, viewModel: WinnerMapViewModel = hiltViewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val mapHeight = minOf(LottoSize.Map, LocalConfiguration.current.screenHeightDp.dp * MAP_MAX_RATIO)
    val korea = remember(mapHeight) { koreaAt(mapHeight) }
    val camera = rememberCameraPositionState { position = korea }
    var showRoundList by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    // 지도 키가 없으면 지도 대신 빈 칸(키는 local.properties MAPS_API_KEY)
    val hasMapKey = remember {
        runCatching {
            context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
                .metaData?.getString("com.google.android.geo.API_KEY").isNullOrBlank().not()
        }.getOrDefault(false)
    }

    val loaded = ui.load as? StoreLoad.Loaded
    val items = remember(loaded) { loaded?.summary?.stores.orEmpty().map { StoreItem(it.key, it) } }

    // 판매점을 고르면 그곳으로 간다. 고른 것을 풀 때는 보던 자리에 그대로 둔다(0035)
    LaunchedEffect(ui.selected) {
        val item = items.firstOrNull { it.key == ui.selected } ?: return@LaunchedEffect
        runCatching { camera.animate(CameraUpdateFactory.newLatLngZoom(item.position, 15f), LottoMotion.MAP) }
    }
    // 목록에서 고른 카드의 [길찾기]가 펼쳐진 뒤 아래가 가려져 있으면 보일 만큼만 올린다
    suspend fun revealCard(key: String) {
        delay(LottoMotion.NORMAL + 50L)
        val info = listState.layoutInfo
        val card = info.visibleItemsInfo.firstOrNull { it.key == key } ?: return
        val hidden = card.offset + card.size - info.viewportEndOffset
        if (hidden > 0) listState.animateScrollBy(hidden.toFloat())
    }
    // 회차가 바뀌면 전국으로, 목록은 맨 위로
    LaunchedEffect(ui.round) {
        listState.scrollToItem(0)
        runCatching { camera.animate(CameraUpdateFactory.newCameraPosition(korea), LottoMotion.MAP) }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(LottoColor.White).navigationBarsPadding()) {
            LottoTopBar("1등 판매점 지도", onBack, background = LottoColor.White)
            RoundStepper(
                title = "${ui.round}회",
                subtitle = if (loaded != null) "${ui.date} 추첨 · ${loaded.games}게임" else ui.date,
                canPrev = ui.round > 1,
                canNext = ui.round < ui.latest,
                onPrev = viewModel::prev,
                onNext = viewModel::next,
                onTitleClick = {
                    viewModel.log(AnalyticsEvent.MAP_ROUND_LIST_OPEN)
                    showRoundList = true
                },
            )
            // 지도는 목록 밖에 둔다. 같은 스크롤 안에 두면 지도를 밀 때 목록이 먼저 움직인다(0035)
            Box(
                Modifier.fillMaxWidth().padding(horizontal = LottoSpace.L).height(mapHeight).clip(LottoRadius.Box).background(LottoColor.MapWater),
            ) {
                if (hasMapKey) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = camera,
                        uiSettings = MapUiSettings(zoomControlsEnabled = false, mapToolbarEnabled = false, myLocationButtonEnabled = false, rotationGesturesEnabled = false, tiltGesturesEnabled = false),
                        onMapClick = { if (ui.selected != null) viewModel.select(null, null) },
                    ) {
                        Clustering(
                            items = items,
                            onClusterClick = { cluster ->
                                viewModel.log(AnalyticsEvent.MAP_CLUSTER_CLICK)
                                val b = LatLngBounds.builder().apply { cluster.items.forEach { include(it.position) } }.build()
                                scope.launch { runCatching { camera.animate(CameraUpdateFactory.newLatLngBounds(b, 120), LottoMotion.MAP) } }
                                true
                            },
                            onClusterItemClick = { item ->
                                viewModel.select(item.key, Value.PIN)
                                val idx = items.indexOf(item)
                                if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) }
                                true
                            },
                            clusterContent = { cluster -> ClusterBubble(cluster.size) },
                            clusterItemContent = { item ->
                                StorePin(item.group.winCount, item.key == ui.selected, item.group.name)
                            },
                        )
                    }
                    MapFloatingButton(
                        "전국 보기",
                        {
                            viewModel.whole()
                            scope.launch { runCatching { camera.animate(CameraUpdateFactory.newCameraPosition(korea), LottoMotion.MAP) } }
                        },
                        Modifier.align(Alignment.TopEnd).padding(LottoSpace.M),
                    )
                } else {
                    Text(
                        "지도를 불러오지 못했습니다", style = LottoType.Body, color = LottoColor.Mute,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
            if (loaded != null) {
                Text(
                    "판매점 ${loaded.summary.stores.size}곳", style = LottoType.Headline, color = LottoColor.Ink,
                    modifier = Modifier.padding(start = LottoSpace.L + LottoSpace.XS, top = LottoSpace.ML, bottom = LottoSpace.S),
                )
            }
            LazyColumn(state = listState, modifier = Modifier.fillMaxWidth().weight(1f)) {
                if (loaded == null) item(key = "state") {
                    AnimatedContent(ui.load, transitionSpec = { fadeIn(tween(LottoMotion.NORMAL)) togetherWith fadeOut(tween(LottoMotion.FAST)) }, label = "state", contentKey = { it::class }) { load ->
                        Column(Modifier.fillMaxWidth().padding(horizontal = LottoSpace.L), verticalArrangement = Arrangement.spacedBy(LottoSpace.SM)) {
                            val retry = @Composable {
                                LottoButton("다시 시도", viewModel::retry, tone = ButtonTone.Soft, height = 52.dp, textStyle = LottoType.BodyLBold, shape = LottoRadius.M, modifier = Modifier.padding(horizontal = 40.dp))
                            }
                            when (load) {
                                StoreLoad.Loading -> {
                                    Spacer(Modifier.height(LottoSpace.L))
                                    repeat(3) { LoadingCard() }
                                }
                                StoreLoad.Failed -> NoticeBlock("판매점 정보를 불러오지 못했습니다", null) { retry() }
                                StoreLoad.NotProvided -> NoticeBlock("${ui.round}회는 판매점 정보가 없습니다.", "동행복권은 ${WinnerMapViewModel.FIRST_STORE_ROUND}회부터 판매점을 알려 줍니다.")
                                StoreLoad.NoWinner -> NoticeBlock("${ui.round}회는 1등 당첨자가 없습니다.", null)
                                StoreLoad.NotReady -> NoticeBlock("${ui.round}회 판매점이 아직 나오지 않았습니다.", "동행복권에 올라오면 볼 수 있습니다.") { retry() }
                                is StoreLoad.Loaded -> Unit
                            }
                        }
                    }
                }
                items(loaded?.summary?.stores.orEmpty(), key = { it.key }) { s ->
                    val selected = s.key == ui.selected
                    StoreCard(
                        store = s,
                        selected = selected,
                        onClick = {
                            viewModel.select(if (selected) null else s.key, Value.LIST)
                            if (!selected) scope.launch { revealCard(s.key) }
                        },
                        onDirections = {
                            viewModel.log(AnalyticsEvent.MAP_DIRECTIONS_CLICK)
                            Intents.directions(context, s.name, s.lat, s.lng)
                        },
                        modifier = Modifier.animateItem().padding(horizontal = LottoSpace.L, vertical = 5.dp),
                    )
                }
                if (loaded != null && loaded.summary.internetCount > 0) {
                    item(key = "net") {
                        Text(
                            buildAnnotatedString {
                                append("인터넷으로 산 1등 ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = LottoColor.Ink)) { append("${loaded.summary.internetCount}명") }
                                append(" (동행복권 홈페이지)")
                            },
                            style = LottoType.Body, color = LottoColor.Mute, textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = LottoSpace.L, vertical = LottoSpace.L),
                        )
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }

        RoundListSheet(
            visible = showRoundList,
            rounds = ui.rounds,
            current = ui.round,
            onSelect = { no ->
                showRoundList = false
                viewModel.pickRound(no)
            },
            onDismiss = { showRoundList = false },
        )
    }
}
