package com.lucky_lotto.mvi_test.screen.qr

import com.lucky_lotto.mvi_test.designsystem.component.DockSpacer
import com.lucky_lotto.mvi_test.designsystem.component.measureDock
import com.lucky_lotto.mvi_test.designsystem.component.rememberDockSpace
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Value
import com.lucky_lotto.domain.lotto.RoundCalendar
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.ads.LocalAds
import com.lucky_lotto.mvi_test.designsystem.component.BottomPanel
import com.lucky_lotto.mvi_test.designsystem.component.ButtonTone
import com.lucky_lotto.mvi_test.designsystem.component.CountdownCircle
import com.lucky_lotto.mvi_test.designsystem.component.DialogButton
import com.lucky_lotto.mvi_test.designsystem.component.LoadingBalls
import com.lucky_lotto.mvi_test.designsystem.component.LocalToast
import com.lucky_lotto.mvi_test.designsystem.component.LottoButton
import com.lucky_lotto.mvi_test.designsystem.component.LottoDialog
import com.lucky_lotto.mvi_test.designsystem.component.LottoTopBar
import com.lucky_lotto.mvi_test.designsystem.component.OutlineBox
import com.lucky_lotto.mvi_test.designsystem.component.QrResultHead
import com.lucky_lotto.mvi_test.designsystem.component.ScanOverlay
import com.lucky_lotto.mvi_test.designsystem.component.TicketRankRow
import com.lucky_lotto.mvi_test.designsystem.component.WinningBalls
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSize
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.designsystem.theme.LottoType
import com.lucky_lotto.mvi_test.util.Intents
import kotlinx.coroutines.delay

private val COUNT_WORD = listOf("", "한", "두", "세", "네", "다섯")
private val LETTERS = listOf("A", "B", "C", "D", "E")

@Composable
fun QrScreen(onClose: () -> Unit, viewModel: QrViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val ads = LocalAds.current
    val toast = LocalToast.current

    fun granted() = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    var hasCamera by remember { mutableStateOf(granted()) }
    var askSettings by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        viewModel.onPermission(ok)
        hasCamera = ok
        if (!ok) askSettings = true
    }
    // 처음이면 휴대폰 권한 창, 예전에 거절했으면 설정 안내(screens.md 3절)
    LaunchedEffect(Unit) {
        if (!hasCamera) {
            if (!viewModel.cameraAsked()) { viewModel.setCameraAsked(); launcher.launch(Manifest.permission.CAMERA) }
            else askSettings = true
        }
    }
    // 설정에서 켜고 돌아오면 바로 카메라
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME && !hasCamera && granted()) { hasCamera = true; askSettings = false }
        }
        lifecycle.lifecycle.addObserver(obs)
        onDispose { lifecycle.lifecycle.removeObserver(obs) }
    }

    val resultMode = state is QrState.Result || state is QrState.NotDrawn || state is QrState.NoRound || state is QrState.Checking

    Box(Modifier.fillMaxSize().background(if (resultMode) LottoColor.White else LottoColor.Camera)) {
        AnimatedContent(resultMode, transitionSpec = { fadeIn(tween(LottoMotion.NORMAL)) togetherWith fadeOut(tween(LottoMotion.FAST)) }, label = "qr") { result ->
            if (!result) {
                Box(Modifier.fillMaxSize()) {
                    if (hasCamera) {
                        CameraPreview(onText = { text ->
                            if (viewModel.onScanned(text)) Intents.vibrate(context)
                        })
                    }
                    Column(Modifier.fillMaxSize()) {
                        LottoTopBar("QR 당첨 확인", onClose, background = LottoColor.Camera.copy(alpha = 0.6f), contentColor = LottoColor.White)
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { ScanOverlay() }
                    }
                }
            } else {
                QrResultContent(state, onRescan = { viewModel.rescan(Value.RESULT) }, onClose = onClose)
            }
        }

        // 읽음 → 3초 숫자 → 광고 → 결과
        val found = state as? QrState.Found
        var left by remember { mutableIntStateOf(3) }
        var progress by remember { mutableFloatStateOf(1f) }
        LaunchedEffect(found) {
            if (found == null) return@LaunchedEffect
            val total = 3000L
            val t0 = System.currentTimeMillis()
            while (true) {
                val e = System.currentTimeMillis() - t0
                if (e >= total) break
                left = (3 - (e / 1000)).toInt().coerceAtLeast(1)
                progress = 1f - e / total.toFloat()
                delay(50)
            }
            progress = 0f
            val done = { viewModel.showResult() }
            ads?.showQrAd(onDone = done, onFail = { toast.show("광고를 불러오지 못했습니다") }) ?: done()
        }
        LottoDialog(
            visible = found != null,
            title = "확인했습니다",
            message = "짧은 광고 뒤에\n당첨 결과를 보여 드립니다",
            buttons = emptyList(),
            onDismiss = { viewModel.cancelFound() },
            extra = { CountdownCircle(left, progress, Modifier.padding(top = LottoSpace.XL)) },
        )
        LottoDialog(
            visible = state is QrState.Invalid,
            title = "로또 용지의 QR이 아닙니다",
            message = "복권 용지 아래쪽의 QR 코드를\n다시 찍어 주세요",
            buttons = listOf(DialogButton("다시 스캔", ButtonTone.Primary) { viewModel.rescan(Value.INVALID) }),
            onDismiss = { viewModel.rescan(Value.INVALID) },
            icon = R.drawable.ic_qr_bad,
            iconTint = LottoColor.Danger,
        )
        LottoDialog(
            visible = askSettings && !hasCamera,
            title = "카메라를 쓸 수 있게 해 주세요",
            message = "QR을 읽으려면 카메라 허용이 필요합니다.\n설정에서 「카메라」를 켜 주세요.",
            buttons = listOf(
                DialogButton("취소", ButtonTone.Sub) { askSettings = false; onClose() },
                DialogButton("설정 열기", ButtonTone.Primary) { viewModel.onSettingsClick(); Intents.appSettings(context) },
            ),
            onDismiss = { askSettings = false; onClose() },
            icon = R.drawable.ic_camera,
        )
    }
}

@Composable
private fun QrResultContent(state: QrState, onRescan: () -> Unit, onClose: () -> Unit) {
    val dock = rememberDockSpace()
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            LottoTopBar("QR 당첨 확인", onClose, background = LottoColor.White)
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = LottoSpace.L),
                verticalArrangement = Arrangement.spacedBy(LottoSpace.M),
            ) {
                when (state) {
                    is QrState.Result -> {
                        val n = state.ranks.size
                        QrResultHead(
                            caption = "${state.round.no}회 · ${RoundCalendar.longDate(state.round.date)} 추첨",
                            title = if (state.best > 0) "${state.best}등 당첨!" else "낙첨",
                            detail = if (state.best > 0) "${COUNT_WORD.getOrElse(n) { "$n" }} 게임 중 ${COUNT_WORD.getOrElse(state.winCount) { "${state.winCount}" }} 게임이 당첨됐습니다"
                            else "${COUNT_WORD.getOrElse(n) { "$n" }} 게임 모두 당첨되지 않았습니다",
                            highlight = state.best > 0,
                        )
                        OutlineBox {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("당첨 번호", style = LottoType.BodySBold, color = LottoColor.Mute, modifier = Modifier.padding(end = LottoSpace.M))
                                WinningBalls(state.round.numbers, state.round.bonus, LottoSize.BallQr - 6.dp, 3.dp)
                            }
                        }
                        OutlineBox {
                            Column {
                                state.ticket.games.forEachIndexed { i, g ->
                                    val r = state.ranks[i]
                                    TicketRankRow(
                                        LETTERS[i], g,
                                        hit = { it in state.round.numbers || (r == 2 && it == state.round.bonus) },
                                        rankText = if (r > 0) "${r}등" else "낙첨",
                                        win = r > 0,
                                    )
                                }
                            }
                        }
                        Text("색이 있는 공이 맞은 번호입니다. 당첨금은 동행복권 발표를 따릅니다.", style = LottoType.BodyS, color = LottoColor.Mute, modifier = Modifier.padding(horizontal = 4.dp))
                    }
                    is QrState.NotDrawn -> {
                        QrResultHead(
                            caption = "${state.ticket.round}회 · ${state.drawDate} 추첨",
                            title = "아직 추첨 전입니다",
                            detail = "토요일 저녁 8시 35분 이후에 다시 확인해 주세요",
                            highlight = false,
                        )
                        TicketBox(state.ticket.games)
                    }
                    is QrState.NoRound -> {
                        QrResultHead(
                            caption = "${state.ticket.round}회",
                            title = "당첨 번호를 아직 받지 못했습니다",
                            detail = "인터넷 연결을 확인하고 잠시 뒤 다시 확인해 주세요",
                            highlight = false,
                        )
                        TicketBox(state.ticket.games)
                    }
                    else -> Box(Modifier.fillMaxWidth().padding(top = 80.dp), contentAlignment = Alignment.Center) {
                        LoadingBalls(LottoSize.BallCard, 4.dp)
                    }
                }
                DockSpacer(dock)
            }
        }
        BottomPanel(Modifier.align(Alignment.BottomCenter).measureDock(dock)) {
            Row(horizontalArrangement = Arrangement.spacedBy(LottoSpace.SM)) {
                LottoButton("다시 스캔", onRescan, Modifier.weight(1f), tone = ButtonTone.Sub)
                LottoButton("확인", onClose, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TicketBox(games: List<List<Int>>) = OutlineBox {
    Column { games.forEachIndexed { i, g -> TicketRankRow(LETTERS[i], g, hit = { true }, rankText = null, win = false) } }
}

/** CameraX + ML Kit 로 QR 만 읽는다 */
@Composable
private fun CameraPreview(onText: (String) -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val scanner = remember {
        BarcodeScanning.getClient(BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build())
    }
    val controller = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
            setImageAnalysisAnalyzer(
                ContextCompat.getMainExecutor(context),
                MlKitAnalyzer(listOf(scanner), ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED, ContextCompat.getMainExecutor(context)) { r ->
                    r.getValue(scanner)?.firstOrNull()?.rawValue?.let(onText)
                },
            )
        }
    }
    DisposableEffect(owner) {
        controller.bindToLifecycle(owner)
        onDispose { controller.unbind(); scanner.close() }
    }
    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                this.controller = controller
            }
        },
        modifier = Modifier.fillMaxSize(),
    )
}

