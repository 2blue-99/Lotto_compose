package com.lucky_lotto.mvi_test.screen.settings

import androidx.lifecycle.ViewModel
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Param
import com.lucky_lotto.domain.repository.AnalyticsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(private val analytics: AnalyticsRepository) : ViewModel() {
    fun log(event: String) = analytics.log(event, emptyMap())
    fun purchase(result: String) = analytics.log(AnalyticsEvent.COFFEE_PURCHASE, mapOf(Param.RESULT to result))
}
