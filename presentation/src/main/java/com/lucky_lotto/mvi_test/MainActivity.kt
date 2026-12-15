package com.lucky_lotto.mvi_test

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.lifecycleScope
import com.lucky_lotto.domain.repository.UserRepository
import com.lucky_lotto.mvi_test.ads.AdController
import com.lucky_lotto.mvi_test.app.LottoApp
import com.lucky_lotto.mvi_test.app.MainViewModel
import com.lucky_lotto.mvi_test.designsystem.theme.LottoTheme
import com.lucky_lotto.mvi_test.util.BillingManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var userRepository: UserRepository
    private val viewModel: MainViewModel by viewModels()
    private lateinit var ads: AdController
    private lateinit var billing: BillingManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
        )
        ads = AdController(this, viewModel.analytics, userRepository, lifecycleScope)
        billing = BillingManager(this).also { it.checkUnfinished() }
        setContent {
            LottoTheme {
                LottoApp(viewModel, ads, billing)
            }
        }
    }

    override fun onDestroy() {
        billing.endConnection()
        super.onDestroy()
    }
}
