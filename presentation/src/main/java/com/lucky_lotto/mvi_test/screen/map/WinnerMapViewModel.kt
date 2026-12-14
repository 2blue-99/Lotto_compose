package com.lucky_lotto.mvi_test.screen.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Param
import com.lucky_lotto.domain.lotto.Round
import com.lucky_lotto.domain.lotto.RoundCalendar
import com.lucky_lotto.domain.lotto.StoreSummary
import com.lucky_lotto.domain.repository.AnalyticsRepository
import com.lucky_lotto.domain.repository.LottoRepository
import com.lucky_lotto.domain.repository.StoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface StoreLoad {
    data object Loading : StoreLoad
    data object Failed : StoreLoad
    /** 262회 전 — 동행복권이 판매점을 알려 주지 않는다 */
    data object NotProvided : StoreLoad
    /** 1등이 없는 회차(0037) */
    data object NoWinner : StoreLoad
    /** 1등은 있는데 판매점이 아직 올라오지 않음(0037) */
    data object NotReady : StoreLoad
    data class Loaded(val summary: StoreSummary, val games: Int) : StoreLoad
}

data class MapUi(
    val round: Int = 0,
    val latest: Int = 0,
    /** 회차 고르기 목록(오래된 순) */
    val rounds: List<Round> = emptyList(),
    val date: String = "",
    val load: StoreLoad = StoreLoad.Loading,
    /** 고른 판매점(상호 + 주소) */
    val selected: String? = null,
)

@HiltViewModel
class WinnerMapViewModel @Inject constructor(
    private val lotto: LottoRepository,
    private val stores: StoreRepository,
    private val analytics: AnalyticsRepository,
) : ViewModel() {
    private val _ui = MutableStateFlow(MapUi())
    val ui: StateFlow<MapUi> = _ui.asStateFlow()
    private var rounds: Map<Int, Round> = emptyMap()
    private var job: Job? = null

    init {
        viewModelScope.launch {
            val list = lotto.rounds().first()
            rounds = list.associateBy { it.no }
            val latest = list.lastOrNull()?.no ?: RoundCalendar.latestRound()
            _ui.update { it.copy(latest = latest, rounds = list) }
            open(latest)
        }
    }

    private fun open(no: Int) {
        val date = rounds[no]?.date?.let { RoundCalendar.longDate(it) } ?: RoundCalendar.longDate(RoundCalendar.isoDate(RoundCalendar.drawTimeOf(no)))
        _ui.update { it.copy(round = no, date = date, selected = null, load = StoreLoad.Loading) }
        job?.cancel()
        if (no < FIRST_STORE_ROUND) { _ui.update { it.copy(load = StoreLoad.NotProvided) }; return }
        if (rounds[no]?.firstWinners == 0) { _ui.update { it.copy(load = StoreLoad.NoWinner) }; return }
        job = viewModelScope.launch {
            stores.winnerStores(no)
                .onSuccess { rows ->
                    val s = StoreSummary.of(rows)
                    _ui.update { if (it.round == no) it.copy(load = if (s.isEmpty) StoreLoad.NotReady else StoreLoad.Loaded(s, rows.size)) else it }
                }
                .onFailure {
                    analytics.log(AnalyticsEvent.MAP_LOAD_FAIL, emptyMap())
                    _ui.update { s -> if (s.round == no) s.copy(load = StoreLoad.Failed) else s }
                }
        }
    }

    fun prev() { val r = _ui.value.round; if (r > 1) { log(AnalyticsEvent.MAP_ROUND_PREV); open(r - 1) } }
    fun next() { val r = _ui.value.round; if (r < _ui.value.latest) { log(AnalyticsEvent.MAP_ROUND_NEXT); open(r + 1) } }
    fun pickRound(no: Int) { log(AnalyticsEvent.MAP_ROUND_SELECT); if (no != _ui.value.round) open(no) }
    fun retry() { log(AnalyticsEvent.MAP_RETRY_CLICK); open(_ui.value.round) }

    fun select(key: String?, from: String?) {
        if (key != null && from != null) analytics.log(AnalyticsEvent.MAP_STORE_CLICK, mapOf(Param.FROM to from))
        _ui.update { it.copy(selected = key) }
    }

    fun whole() { log(AnalyticsEvent.MAP_WHOLE_CLICK); _ui.update { it.copy(selected = null) } }

    fun log(e: String) = analytics.log(e, emptyMap())

    companion object {
        const val FIRST_STORE_ROUND = 262
    }
}
