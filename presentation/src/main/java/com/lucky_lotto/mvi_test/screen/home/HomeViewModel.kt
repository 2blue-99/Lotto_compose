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
import com.lucky_lotto.domain.repository.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val lotto: LottoRepository,
    network: NetworkMonitor,
    val analytics: AnalyticsRepository,
) : ViewModel() {
    val rounds: StateFlow<List<Round>?> = lotto.rounds().stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val records: StateFlow<List<DrawRecord>?> = lotto.records().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** 앱을 켜고 처음 받는 동안만 true. 다시 받을 때는 조용히 받는다(0037) */
    private val _updating = MutableStateFlow(true)
    val updating: StateFlow<Boolean> = _updating.asStateFlow()

    /** 지금 나와 있어야 할 최신 회차(한국 시간) */
    private val _latestNo = MutableStateFlow(RoundCalendar.latestRound())
    val latestNo: StateFlow<Int> = _latestNo.asStateFlow()

    private var updateJob: Job? = null

    init {
        // 인터넷이 다시 연결되면 빠진 회차를 받는다(0037). 막 연결된 순간에는 실패하기 쉬워 조금 기다린다
        viewModelScope.launch {
            network.isOnline.distinctUntilChanged().drop(1).filter { it }.collect {
                delay(ONLINE_WAIT_MS)
                refresh()
            }
        }
    }

    /** 홈이 보일 때마다 빠진 회차를 받는다. 실패는 알리지 않는다(0016 · 0037) */
    fun refresh() {
        _latestNo.value = RoundCalendar.latestRound()
        if (updateJob?.isActive == true) return
        updateJob = viewModelScope.launch {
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

    private companion object {
        const val ONLINE_WAIT_MS = 1000L
    }
}
