package com.lucky_lotto.mvi_test.screen.lucky

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Param
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Value
import com.lucky_lotto.domain.lotto.DrawKind
import com.lucky_lotto.domain.lotto.LottoMath
import com.lucky_lotto.domain.lotto.NumberGenerator
import com.lucky_lotto.domain.lotto.TextFormat
import com.lucky_lotto.domain.model.Keyword
import com.lucky_lotto.domain.repository.AnalyticsRepository
import com.lucky_lotto.domain.repository.LottoRepository
import com.lucky_lotto.domain.repository.UserRepository
import com.lucky_lotto.mvi_test.designsystem.component.DrumState
import com.lucky_lotto.mvi_test.designsystem.component.ResultRowUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class DrawPhase { Idle, Running, Done }

data class LuckyUi(
    val input: String = "",
    val phase: DrawPhase = DrawPhase.Idle,
    /** 추첨할 때의 키워드 — 결과 · 저장 · 공유는 이 값을 쓴다(0009) */
    val drawnKeyword: String = "",
    val games: List<List<Int>> = emptyList(),
    val shown: List<Int> = List(5) { 0 },
    val saved: Boolean = false,
) {
    val rows: List<ResultRowUi>
        get() = games.mapIndexed { i, g -> ResultRowUi(g, LottoMath.stats(g), shown[i]) }
}

@HiltViewModel
class LuckyViewModel @Inject constructor(
    private val user: UserRepository,
    private val lotto: LottoRepository,
    private val analytics: AnalyticsRepository,
) : ViewModel() {
    val recent: StateFlow<List<Keyword>?> = user.keywords().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _ui = MutableStateFlow(LuckyUi())
    val ui: StateFlow<LuckyUi> = _ui.asStateFlow()

    val drum = DrumState()
    private var keywordFrom = Value.TYPED
    private var drumTapped = false
    private var job: Job? = null

    fun onInput(text: String) {
        keywordFrom = Value.TYPED
        _ui.update { it.copy(input = text) }
    }

    fun onRecentChip(k: Keyword) {
        log(AnalyticsEvent.LUCKY_RECENT_CHIP_CLICK)
        keywordFrom = Value.RECENT
        _ui.update { it.copy(input = k.title) }
    }

    fun onSuggestChip(text: String) {
        log(AnalyticsEvent.LUCKY_SUGGEST_CHIP_CLICK)
        keywordFrom = Value.SUGGEST
        _ui.update { it.copy(input = text) }
    }

    fun deleteRecent(k: Keyword) = viewModelScope.launch {
        log(AnalyticsEvent.LUCKY_RECENT_CHIP_DELETE)
        user.deleteKeyword(k.id)
    }

    fun onDrumTap() {
        if (!drumTapped) { drumTapped = true; log(AnalyticsEvent.LUCKY_DRUM_TAP) }
    }

    fun onHowOpen() = log(AnalyticsEvent.LUCKY_HOW_OPEN)

    /** 빈칸이면 false(안내는 화면이 띄움) */
    fun canStart(): Boolean {
        if (_ui.value.input.isBlank()) { log(AnalyticsEvent.LUCKY_EMPTY_KEYWORD); return false }
        return true
    }

    /** 광고 뒤 실제 추첨. 타이밍은 lucky-draw.html 과 같다 */
    fun run() {
        val kw = _ui.value.input.trim()
        if (kw.isEmpty() || _ui.value.phase == DrawPhase.Running) return
        analytics.log(AnalyticsEvent.LUCKY_DRAW_START, mapOf(Param.KEYWORD_FROM to keywordFrom))
        viewModelScope.launch { user.addKeyword(kw) }
        val games = NumberGenerator.lucky(kw)
        _ui.update { LuckyUi(input = it.input, phase = DrawPhase.Running, drawnKeyword = kw, games = games) }
        job?.cancel()
        job = viewModelScope.launch {
            drum.putBackAll()
            drum.mix(55); delay(950)
            games[0].forEachIndexed { k, n ->
                drum.takeOut(listOf(n)); setShown(0, k + 1); delay(200)
            }
            for (i in 1 until games.size) {
                drum.putBackAll(); drum.mix(18); delay(330)
                drum.takeOut(games[i]); setShown(i, 6); delay(380)
            }
            delay(200)
            finish()
        }
    }

    fun skip() {
        if (_ui.value.phase != DrawPhase.Running) return
        analytics.log(AnalyticsEvent.DRAW_SKIP, typeParam)
        job?.cancel(); finish()
    }

    private fun finish() {
        drum.putBackAll()
        _ui.update { it.copy(phase = DrawPhase.Done, shown = List(5) { 6 }) }
        viewModelScope.launch { user.addDraw() }
    }

    private fun setShown(i: Int, n: Int) = _ui.update { s -> s.copy(shown = s.shown.toMutableList().also { it[i] = n }) }

    fun again() {
        analytics.log(AnalyticsEvent.RESULT_AGAIN_CLICK, typeParam)
        job?.cancel(); drum.putBackAll()
        _ui.update { LuckyUi(input = it.input) }
    }

    fun save() {
        val s = _ui.value
        if (s.saved || s.phase != DrawPhase.Done) return
        _ui.update { it.copy(saved = true) }
        analytics.log(AnalyticsEvent.RESULT_SAVE, typeParam)
        viewModelScope.launch { lotto.saveRecord(DrawKind.LUCKY, s.drawnKeyword, s.games) }
    }

    fun shareText(packageName: String): String = with(_ui.value) {
        TextFormat.shareText(DrawKind.LUCKY, drawnKeyword, games, packageName)
    }

    fun logCopy() = analytics.log(AnalyticsEvent.RESULT_COPY, typeParam)
    fun logShare() = analytics.log(AnalyticsEvent.RESULT_SHARE, typeParam)

    private val typeParam = mapOf(Param.TYPE to DrawKind.LUCKY.eventValue)
    private fun log(e: String) = analytics.log(e, emptyMap())
}
