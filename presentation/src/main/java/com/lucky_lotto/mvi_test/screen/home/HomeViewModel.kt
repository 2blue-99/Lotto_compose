package com.lucky_lotto.mvi_test.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Param
import com.lucky_lotto.domain.lotto.DrawRecord
import com.lucky_lotto.domain.lotto.Round
import com.lucky_lotto.domain.lotto.RoundCalendar
import com.lucky_lotto.domain.repository.AnalyticsRepository
import com.lucky_lotto.domain.repository.LottoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val lotto: LottoRepository,
    val analytics: AnalyticsRepository,
) : ViewModel() {
    val rounds: StateFlow<List<Round>?> = lotto.rounds().stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val records: StateFlow<List<DrawRecord>?> = lotto.records().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _updating = MutableStateFlow(true)
    val updating: StateFlow<Boolean> = _updating.asStateFlow()

    /** 지금 나와 있어야 할 최신 회차(한국 시간) */
    val latestNo: Int = RoundCalendar.latestRound()

    init {
        // 홈을 열 때 빠진 회차를 받는다. 실패는 알리지 않는다(0016)
        viewModelScope.launch {
            lotto.updateRounds()
            _updating.value = false
        }
    }

    fun delete(record: DrawRecord) = viewModelScope.launch {
        lotto.deleteRecord(record.savedAt)
        log(AnalyticsEvent.RECORD_DELETE, record)
    }

    fun log(event: String, record: DrawRecord) =
        analytics.log(event, mapOf(Param.TYPE to record.kind.eventValue))

    fun log(event: String, params: Map<String, Any> = emptyMap()) = analytics.log(event, params)
}
