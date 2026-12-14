package com.lucky_lotto.mvi_test.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Value
import com.lucky_lotto.mvi_test.BuildConfig
import com.lucky_lotto.mvi_test.R
import com.lucky_lotto.mvi_test.app.LocalBilling
import com.lucky_lotto.mvi_test.designsystem.component.ButtonTone
import com.lucky_lotto.mvi_test.designsystem.component.CoffeeCard
import com.lucky_lotto.mvi_test.designsystem.component.DialogButton
import com.lucky_lotto.mvi_test.designsystem.component.FootNote
import com.lucky_lotto.mvi_test.designsystem.component.GroupLabel
import com.lucky_lotto.mvi_test.designsystem.component.LocalToast
import com.lucky_lotto.mvi_test.designsystem.component.LottoDialog
import com.lucky_lotto.mvi_test.designsystem.component.LottoTopBar
import com.lucky_lotto.mvi_test.designsystem.component.SettingGroup
import com.lucky_lotto.mvi_test.designsystem.component.SettingRow
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.LottoSpace
import com.lucky_lotto.mvi_test.util.BillingState
import com.lucky_lotto.mvi_test.util.Intents

@Composable
fun SettingsScreen(onBack: () -> Unit, onLicenses: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val toast = LocalToast.current
    val billing = LocalBilling.current
    val flow = remember(billing) { billing?.state ?: kotlinx.coroutines.flow.MutableStateFlow<BillingState>(BillingState.Idle) }
    val state by flow.collectAsStateWithLifecycle()
    var thanks by remember { mutableStateOf(false) }

    LaunchedEffect(state) {
        when (val s = state) {
            BillingState.Success -> { viewModel.purchase(Value.SUCCESS); thanks = true; billing?.resetState() }
            BillingState.Pending -> { viewModel.purchase(Value.PENDING); toast.show("결제가 완료되면 반영됩니다"); billing?.resetState() }
            BillingState.Canceled -> { viewModel.purchase(Value.CANCEL); billing?.resetState() }
            is BillingState.Error -> { viewModel.purchase(Value.ERROR); toast.show(s.message); billing?.resetState() }
            else -> Unit
        }
    }

    Box(Modifier.fillMaxSize().background(LottoColor.Paper)) {
        Column(Modifier.fillMaxSize()) {
            LottoTopBar("설정", onBack, background = LottoColor.Paper)
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = LottoSpace.L),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CoffeeCard(
                    onClick = { viewModel.log(AnalyticsEvent.SETTINGS_COFFEE_CLICK); billing?.startPurchase() },
                    busy = state == BillingState.Loading,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Column(Modifier.fillMaxWidth()) {
                    GroupLabel("도움")
                    SettingGroup {
                        SettingRow(R.drawable.ic_star, "리뷰 남기기", onClick = { viewModel.log(AnalyticsEvent.SETTINGS_REVIEW_CLICK); Intents.openStore(context) })
                        SettingRow(R.drawable.ic_mail, "문의하기", showDivider = true, onClick = {
                            viewModel.log(AnalyticsEvent.SETTINGS_CONTACT_CLICK)
                            Intents.mail(context, BuildConfig.DEVELOPER_EMAIL, "[행운로또] 문의 (앱 ${BuildConfig.VERSION_NAME})")
                        })
                    }
                    GroupLabel("앱 정보")
                    SettingGroup {
                        SettingRow(R.drawable.ic_info, "앱 버전", value = BuildConfig.VERSION_NAME)
                        SettingRow(R.drawable.ic_doc, "오픈소스 라이선스", showDivider = true, onClick = { viewModel.log(AnalyticsEvent.SETTINGS_LICENSE_CLICK); onLicenses() })
                    }
                }
                FootNote("행운로또 · 당첨 번호는 동행복권 발표를 따릅니다")
            }
        }
        LottoDialog(
            visible = thanks,
            title = "커피 감사합니다!",
            message = "보내 주신 응원으로 더 좋은 앱을 만들겠습니다.",
            buttons = listOf(DialogButton("확인", ButtonTone.Primary) { thanks = false }),
            onDismiss = { thanks = false },
            icon = R.drawable.ic_cup,
        )
    }
}
