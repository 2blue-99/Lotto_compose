package com.lucky_lotto.mvi_test.screen.map

import android.content.pm.PackageManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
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
import com.lucky_lotto.mvi_test.designsystem.component.RoundStepper
import com.lucky_lotto.mvi_test.designsystem.component.StoreCard
import com.lucky_lotto.mvi_test.designsystem.component.StorePin
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoRadius
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType
import com.lucky_lotto.mvi_test.util.Intents
import kotlinx.coroutines.launch

/** 전국이 다 보이는 자리 */
private val KOREA = CameraPosition.fromLatLngZoom(LatLng(35.95, 127.75), 6.2f)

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
    val camera = rememberCameraPositionState { position = KOREA }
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

    // 판매점을 고르면 그곳으로, 아니면 전국으로(약 0.6초)
    LaunchedEffect(ui.selected, items) {
        val s = items.firstOrNull { it.key == ui.selected }
        runCatching {
            if (s != null) camera.animate(CameraUpdateFactory.newLatLngZoom(s.position, 15f), LottoMotion.MAP)
            else camera.animate(CameraUpdateFactory.newCameraPosition(KOREA), LottoMotion.MAP)
        }
    }

    Column(Modifier.fillMaxSize().background(LottoColor.White)) {
        LottoTopBar("1등 판매점 지도", onBack, background = LottoColor.White)
        LazyColumn(state = listState, modifier = Modifier.weight(1f).navigationBarsPadding()) {
            item(key = "stepper") {
                RoundStepper(
                    title = "${ui.round}회 1등",
                    subtitle = if (loaded != null) "${ui.date} 추첨 · ${loaded.games}게임" else ui.date,
                    canPrev = ui.round > 1,
                    canNext = ui.round < ui.latest,
                    onPrev = viewModel::prev,
                    onNext = viewModel::next,
                )
            }
            item(key = "map") {
                Box(
                    Modifier.fillMaxWidth().padding(horizontal = LottoSpace.L).height(300.dp).clip(LottoRadius.Box).background(LottoColor.MapWater),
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
                                    if (idx >= 0) scope.launch { listState.animateScrollToItem(3 + idx) }
                                    true
                                },
                                clusterContent = { cluster -> ClusterBubble(cluster.size) },
                                clusterItemContent = { item ->
                                    StorePin(item.group.winCount, item.key == ui.selected, item.group.name)
                                },
                            )
                        }
                    } else {
                        Text(
                            "지도를 불러오지 못했습니다", style = LottoType.Body, color = LottoColor.Mute,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                    if (hasMapKey) MapFloatingButton("전국 보기", viewModel::whole, Modifier.align(Alignment.TopEnd).padding(LottoSpace.M))
                }
            }
            item(key = "list") {
                AnimatedContent(ui.load, transitionSpec = { fadeIn(tween(LottoMotion.NORMAL)) togetherWith fadeOut(tween(LottoMotion.FAST)) }, label = "list", contentKey = { it::class }) { load ->
                    Column(Modifier.padding(horizontal = LottoSpace.L), verticalArrangement = Arrangement.spacedBy(LottoSpace.SM)) {
                        when (load) {
                            StoreLoad.Loading -> {
                                androidx.compose.foundation.layout.Spacer(Modifier.height(LottoSpace.L))
                                repeat(3) { LoadingCard() }
                            }
                            StoreLoad.Failed -> NoticeBlock("판매점 정보를 불러오지 못했습니다", null) {
                                LottoButton("다시 시도", viewModel::retry, tone = ButtonTone.Soft, height = 52.dp, textStyle = LottoType.BodyLBold, shape = LottoRadius.M, modifier = Modifier.padding(horizontal = 40.dp))
                            }
                            StoreLoad.NotProvided -> NoticeBlock("${ui.round}회는 판매점 정보가 없습니다.", "동행복권은 ${WinnerMapViewModel.FIRST_STORE_ROUND}회부터 판매점을 알려 줍니다.")
                            is StoreLoad.Loaded -> Text(
                                "판매점 ${load.summary.stores.size}곳", style = LottoType.Headline, color = LottoColor.Ink,
                                modifier = Modifier.padding(start = 6.dp, top = LottoSpace.XL, bottom = 2.dp),
                            )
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
                        if (!selected) scope.launch { listState.animateScrollToItem(0) }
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
            item { androidx.compose.foundation.layout.Spacer(Modifier.height(24.dp)) }
        }
    }
}
