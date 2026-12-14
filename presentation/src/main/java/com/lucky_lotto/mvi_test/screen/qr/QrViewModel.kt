package com.lucky_lotto.mvi_test.screen.qr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Param
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Value
import com.lucky_lotto.domain.lotto.LottoMath
import com.lucky_lotto.domain.lotto.QrTicket
import com.lucky_lotto.domain.lotto.QrTicketParser
import com.lucky_lotto.domain.lotto.Round
import com.lucky_lotto.domain.lotto.RoundCalendar
import com.lucky_lotto.domain.repository.AnalyticsRepository
import com.lucky_lotto.domain.repository.LottoRepository
import com.lucky_lotto.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface QrState {
    data object Scanning : QrState
    /** 로또 용지가 아닌 QR */
    data object Invalid : QrState
    /** 읽음 — 3초 뒤 광고 */
    data class Found(val ticket: QrTicket) : QrState
    /** 결과를 맞춰 보는 중 */
    data object Checking : QrState
    data class Result(val ticket: QrTicket, val round: Round, val ranks: List<Int>) : QrState {
        val best: Int get() = ranks.filter { it > 0 }.minOrNull() ?: 0
        val winCount: Int get() = ranks.count { it > 0 }
    }
    data class NotDrawn(val ticket: QrTicket, val drawDate: String) : QrState
    /** 추첨은 지났는데 회차 정보를 아직 못 받음 */
    data class NoRound(val ticket: QrTicket) : QrState
}

@HiltViewModel
class QrViewModel @Inject constructor(
    private val lotto: LottoRepository,
    private val user: UserRepository,
    private val analytics: AnalyticsRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<QrState>(QrState.Scanning)
    val state: StateFlow<QrState> = _state.asStateFlow()

    suspend fun cameraAsked(): Boolean = user.cameraAsked.first()
    fun setCameraAsked() = viewModelScope.launch { user.setCameraAsked() }

    fun onPermission(granted: Boolean) = analytics.log(AnalyticsEvent.QR_PERMISSION_RESULT, mapOf(Param.GRANTED to granted))
    fun onSettingsClick() = analytics.log(AnalyticsEvent.QR_PERMISSION_SETTINGS_CLICK, emptyMap())

    /** 카메라가 읽은 글자. 같은 QR 을 여러 번 읽어도 한 번만 */
    fun onScanned(text: String): Boolean {
        if (_state.value != QrState.Scanning) return false
        val t = QrTicketParser.parse(text)
        if (t == null) {
            analytics.log(AnalyticsEvent.QR_SCAN_INVALID, emptyMap())
            _state.value = QrState.Invalid
        } else {
            analytics.log(AnalyticsEvent.QR_SCAN_SUCCESS, emptyMap())
            _state.value = QrState.Found(t)
        }
        return true
    }

    /** 광고가 끝난 뒤 */
    fun showResult() {
        val t = (_state.value as? QrState.Found)?.ticket ?: return
        _state.value = QrState.Checking
        viewModelScope.launch {
            val drawTime = RoundCalendar.drawTimeOf(t.round)
            if (System.currentTimeMillis() < drawTime) {
                _state.value = QrState.NotDrawn(t, RoundCalendar.longDate(RoundCalendar.isoDate(drawTime)))
                logResult(Value.NOT_DRAWN, 0)
                return@launch
            }
            var r = lotto.round(t.round)
            if (r == null) { lotto.updateRounds(); r = lotto.round(t.round) }
            if (r == null) { _state.value = QrState.NoRound(t); return@launch }
            val ranks = t.games.map { LottoMath.rank(it, r.numbers, r.bonus) }
            val res = QrState.Result(t, r, ranks)
            _state.value = res
            logResult(if (res.best > 0) Value.WIN else Value.LOSE, res.best)
        }
    }

    private fun logResult(result: String, best: Int) {
        analytics.screen(AnalyticsEvent.Screen.QR_RESULT)
        analytics.log(AnalyticsEvent.QR_RESULT_VIEW, mapOf(Param.RESULT to result, Param.BEST_RANK to best))
    }

    /** [다시 스캔]. from = result · invalid */
    fun rescan(from: String) {
        analytics.log(AnalyticsEvent.QR_RESCAN_CLICK, mapOf(Param.FROM to from))
        _state.value = QrState.Scanning
    }

    fun cancelFound() { _state.value = QrState.Scanning }
}
