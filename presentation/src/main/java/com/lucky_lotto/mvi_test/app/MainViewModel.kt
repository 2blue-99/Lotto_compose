package com.lucky_lotto.mvi_test.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Param
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Value
import com.lucky_lotto.domain.lotto.RoundCalendar
import com.lucky_lotto.domain.model.RemoteConfig
import com.lucky_lotto.domain.repository.AnalyticsRepository
import com.lucky_lotto.domain.repository.RemoteConfigRepository
import com.lucky_lotto.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface UpdatePopup {
    data object None : UpdatePopup
    data class Forced(val note: String) : UpdatePopup
    data object Recommend : UpdatePopup
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val remoteConfig: RemoteConfigRepository,
    private val userRepository: UserRepository,
    val analytics: AnalyticsRepository,
) : ViewModel() {
    private val _config = MutableStateFlow<RemoteConfig?>(null)
    val config: StateFlow<RemoteConfig?> = _config.asStateFlow()

    private val _update = MutableStateFlow<UpdatePopup>(UpdatePopup.None)
    val update: StateFlow<UpdatePopup> = _update.asStateFlow()

    init {
        viewModelScope.launch {
            // 받기에 실패하면 지난 값으로 판단한다(operations.md 4절)
            val c = remoteConfig.fetchAndActivate().getOrElse { runCatching { remoteConfig.getConfig() }.getOrNull() } ?: return@launch
            _config.value = c
            when {
                c.forcedUpdate -> show(UpdatePopup.Forced(c.fetchNote), Value.FORCED)
                c.recommendUpdate -> {
                    val today = RoundCalendar.isoDate(System.currentTimeMillis())
                    if (userRepository.lastRecommendDay() != today) {
                        userRepository.setLastRecommendDay(today)
                        show(UpdatePopup.Recommend, Value.RECOMMEND)
                    }
                }
            }
        }
    }

    private fun show(p: UpdatePopup, kind: String) {
        _update.value = p
        analytics.log(AnalyticsEvent.UPDATE_POPUP_VIEW, mapOf(Param.KIND to kind))
    }

    fun onUpdateClick() {
        val kind = if (_update.value is UpdatePopup.Forced) Value.FORCED else Value.RECOMMEND
        analytics.log(AnalyticsEvent.UPDATE_CLICK, mapOf(Param.KIND to kind))
        if (_update.value is UpdatePopup.Recommend) _update.value = UpdatePopup.None
    }

    fun onLater() {
        analytics.log(AnalyticsEvent.UPDATE_LATER_CLICK, emptyMap())
        _update.value = UpdatePopup.None
    }

    /** 업데이트 팝업이 떠 있으면 평가 창을 겹쳐 띄우지 않는다(0038) */
    suspend fun isReviewDue(): Boolean = _update.value is UpdatePopup.None && userRepository.isReviewDue()
    suspend fun setReviewAsked() = userRepository.setReviewAsked()

    fun screen(name: String) = analytics.screen(name)
}
