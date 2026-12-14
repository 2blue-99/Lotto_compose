package com.lucky_lotto.mvi_test.app

import com.lucky_lotto.mvi_test.designsystem.component.dismissKeyboardOnOutsideTap
import com.lucky_lotto.mvi_test.designsystem.component.LocalTypingArea
import com.lucky_lotto.mvi_test.designsystem.component.TypingArea
import androidx.compose.ui.platform.LocalFocusManager
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lucky_lotto.mvi_test.ads.AdController
import com.lucky_lotto.mvi_test.ads.LocalAds
import com.lucky_lotto.mvi_test.designsystem.component.ButtonTone
import com.lucky_lotto.mvi_test.designsystem.component.DialogButton
import com.lucky_lotto.mvi_test.designsystem.component.LocalToast
import com.lucky_lotto.mvi_test.designsystem.component.LottoDialog
import com.lucky_lotto.mvi_test.designsystem.component.ToastHost
import com.lucky_lotto.mvi_test.designsystem.component.ToastState
import com.lucky_lotto.mvi_test.designsystem.theme.LocalReduceMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoMotion
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.screen.gosu.GosuScreen
import com.lucky_lotto.mvi_test.screen.home.HomeScreen
import com.lucky_lotto.mvi_test.screen.lucky.LuckyScreen
import com.lucky_lotto.mvi_test.screen.map.WinnerMapScreen
import com.lucky_lotto.mvi_test.screen.qr.QrScreen
import com.lucky_lotto.mvi_test.screen.settings.LicenseScreen
import com.lucky_lotto.mvi_test.screen.settings.SettingsScreen
import com.lucky_lotto.mvi_test.util.BillingManager
import com.lucky_lotto.mvi_test.util.Intents
import com.lucky_lotto.mvi_test.util.PlayReview
import kotlinx.coroutines.delay

val LocalBilling = androidx.compose.runtime.staticCompositionLocalOf<BillingManager?> { null }

/** 새 화면의 첫 장면을 다 그린 뒤에 움직이기 시작하도록 조금 늦게 출발한다(0031) */
private fun <T> screenSpec() = tween<T>(LottoMotion.NORMAL, LottoMotion.SCREEN_DELAY, LottoMotion.Standard)

@Composable
fun LottoApp(viewModel: MainViewModel, ads: AdController, billing: BillingManager) {
    val nav = rememberNavController()
    val toast = remember { ToastState() }
    val config by viewModel.config.collectAsStateWithLifecycle()
    val update by viewModel.update.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val reduce = LocalReduceMotion.current

    config?.let { ads.updateConfig(it.adShowProbability, it.adCooldownMinutes) }
    ScreenViewLogger(nav) { viewModel.screen(it) }
    ReviewAfterDraw(nav, viewModel)

    val typing = remember { TypingArea() }
    val focus = LocalFocusManager.current
    CompositionLocalProvider(LocalToast provides toast, LocalAds provides ads, LocalBilling provides billing, LocalTypingArea provides typing) {
        Box(Modifier.fillMaxSize().background(LottoColor.Paper).dismissKeyboardOnOutsideTap(typing, focus)) {
            NavHost(
                navController = nav,
                startDestination = Routes.HOME,
                enterTransition = { if (reduce) fadeIn(tween(LottoMotion.FAST)) else slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, screenSpec()) },
                exitTransition = { if (reduce) fadeOut(tween(LottoMotion.FAST)) else slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, screenSpec()) { it / 4 } + fadeOut(screenSpec(), 0.6f) },
                popEnterTransition = { if (reduce) fadeIn(tween(LottoMotion.FAST)) else slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, screenSpec()) { it / 4 } + fadeIn(screenSpec(), 0.6f) },
                popExitTransition = { if (reduce) fadeOut(tween(LottoMotion.FAST)) else slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, screenSpec()) },
            ) {
                composable(Routes.HOME) { HomeScreen(onOpen = { nav.navigateOnce(it) }) }
                composable(Routes.LUCKY) { LuckyScreen(onBack = { nav.popBackStack() }) }
                composable(Routes.GOSU) { GosuScreen(onBack = { nav.popBackStack() }) }
                composable(Routes.MAP) { WinnerMapScreen(onBack = { nav.popBackStack() }) }
                composable(Routes.QR) { QrScreen(onClose = { nav.popBackStack() }) }
                composable(Routes.SETTINGS) {
                    SettingsScreen(onBack = { nav.popBackStack() }, onLicenses = { nav.navigateOnce(Routes.LICENSES) })
                }
                composable(Routes.LICENSES) { LicenseScreen(onBack = { nav.popBackStack() }) }
            }
            ToastHost(toast)

            // 업데이트 팝업(operations.md 5절). 강제는 닫을 수 없다
            val u = update
            LottoDialog(
                visible = u is UpdatePopup.Forced,
                title = "새 버전으로 업데이트해 주세요",
                message = (u as? UpdatePopup.Forced)?.note?.takeIf { it.isNotBlank() }
                    ?: "지금 버전에서는 앱을 쓸 수 없습니다. 업데이트 후 다시 열어 주세요.",
                buttons = listOf(DialogButton("업데이트", ButtonTone.Primary) { viewModel.onUpdateClick(); Intents.openStore(context) }),
                onDismiss = null,
                icon = R.drawable.ic_update,
            )
            LottoDialog(
                visible = u is UpdatePopup.Recommend,
                title = "새 버전이 나왔습니다",
                message = "더 편해진 새 버전을 써 보세요.",
                buttons = listOf(
                    DialogButton("나중에", ButtonTone.Sub) { viewModel.onLater() },
                    DialogButton("업데이트", ButtonTone.Primary) { viewModel.onUpdateClick(); Intents.openStore(context) },
                ),
                onDismiss = { viewModel.onLater() },
                icon = R.drawable.ic_update,
            )
        }
    }
}

/** 같은 화면을 두 번 쌓지 않는다(빠르게 두 번 누를 때) */
fun NavHostController.navigateOnce(route: String) {
    if (currentDestination?.route != route) navigate(route) { launchSingleTop = true }
}

/** 추첨 화면에서 홈으로 돌아왔을 때, 추첨을 10번 채웠으면 평가 창을 한 번 요청한다(0038) */
@Composable
private fun ReviewAfterDraw(nav: NavHostController, viewModel: MainViewModel) {
    val activity = LocalActivity.current ?: return
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    var last by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(route) {
        val from = last
        last = route
        if (route != Routes.HOME || (from != Routes.LUCKY && from != Routes.GOSU)) return@LaunchedEffect
        // 화면이 다 넘어온 뒤에 띄운다. 그 사이 다른 화면으로 가면 하지 않는다
        delay(LottoMotion.SCREEN_DELAY + LottoMotion.NORMAL + 300L)
        if (viewModel.isReviewDue()) PlayReview.ask(activity) { viewModel.setReviewAsked() }
    }
}

@Composable
private fun ScreenViewLogger(nav: NavHostController, log: (String) -> Unit) {
    DisposableEffect(nav) {
        val l = androidx.navigation.NavController.OnDestinationChangedListener { _, d, _ ->
            Routes.screenName(d.route)?.let(log)
        }
        nav.addOnDestinationChangedListener(l)
        onDispose { nav.removeOnDestinationChangedListener(l) }
    }
}

