package com.lucky_lotto.mvi_test.screen.gosu

import com.lucky_lotto.domain.lotto.AcLevel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Param
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Value
import com.lucky_lotto.domain.lotto.DrawKind
import com.lucky_lotto.domain.lotto.GosuCondition
import com.lucky_lotto.domain.lotto.GosuDrawResult
import com.lucky_lotto.domain.lotto.LottoMath
import com.lucky_lotto.domain.lotto.NumberCounts
import com.lucky_lotto.domain.lotto.NumberGenerator
import com.lucky_lotto.domain.lotto.SumRange
import com.lucky_lotto.domain.lotto.TextFormat
import com.lucky_lotto.domain.lotto.TopPick
import com.lucky_lotto.domain.lotto.TopPicks
import com.lucky_lotto.domain.repository.AnalyticsRepository
import com.lucky_lotto.domain.repository.LottoRepository
import com.lucky_lotto.domain.repository.UserRepository
import com.lucky_lotto.domain.type.RangeType
import com.lucky_lotto.mvi_test.designsystem.component.ResultRowUi
import com.lucky_lotto.mvi_test.screen.lucky.DrawPhase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

enum class PadMode { Include, Exclude }

enum class GosuNotice { Impossible, NotFound }

data class GosuUi(
    val period: RangeType = RangeType.DEFAULT,
    val counts: NumberCounts? = null,
    val condition: GosuCondition = GosuCondition(),
    val top: TopPicks = TopPicks(),
    val padOpen: Boolean = false,
    val padMode: PadMode = PadMode.Include,
    val phase: DrawPhase = DrawPhase.Idle,
    /** 추첨할 때의 조건 — 결과 · 저장 · 공유는 이 값을 쓴다(0009) */
    val drawnCondition: GosuCondition = GosuCondition(),
    val games: List<List<Int>> = emptyList(),
    val shown: List<Int> = List(5) { 0 },
    /** 물결 출렁임 경과(초). null 이면 멈춤 */
    val wave: Float? = null,
    /** 막대가 초록으로 바뀐 번호(A 게임) */
    val hit: Set<Int> = emptySet(),
    val saved: Boolean = false,
    val notice: GosuNotice? = null,
) {
    val rows: List<ResultRowUi> get() = games.mapIndexed { i, g -> ResultRowUi(g, LottoMath.stats(g), shown[i]) }
    val showResult: Boolean get() = phase != DrawPhase.Idle && games.isNotEmpty()
}

@HiltViewModel
class GosuViewModel @Inject constructor(
    private val lotto: LottoRepository,
    private val user: UserRepository,
    private val analytics: AnalyticsRepository,
) : ViewModel() {
    private val _ui = MutableStateFlow(GosuUi())
    val ui: StateFlow<GosuUi> = _ui.asStateFlow()
    private var job: Job? = null

    init {
        viewModelScope.launch {
            // 조건은 기억한다(0016)
            val saved = user.gosuCondition.first()
            _ui.update { it.copy(condition = saved) }
            loadCounts(RangeType.DEFAULT)
            val top = withContext(Dispatchers.Default) { TopPick.of(lotto.allWinningNumbers()) }
            _ui.update { it.copy(top = top) }
        }
    }

    private suspend fun loadCounts(range: RangeType) {
        val c = lotto.numberCounts(range)
        _ui.update { if (it.period == range) it.copy(counts = c) else it }
    }

    fun selectPeriod(range: RangeType) {
        if (range == _ui.value.period || _ui.value.phase == DrawPhase.Running) return
        analytics.log(AnalyticsEvent.GOSU_PERIOD_SELECT, mapOf(Param.PERIOD to range.eventValue))
        _ui.update { it.copy(period = range) }
        viewModelScope.launch { loadCounts(range) }
    }

    fun togglePad() {
        val open = !_ui.value.padOpen
        analytics.log(AnalyticsEvent.GOSU_PAD_TOGGLE, mapOf(Param.OPEN to open))
        _ui.update { it.copy(padOpen = open) }
    }

    fun setPadMode(m: PadMode) = _ui.update { it.copy(padMode = m) }

    /** 넣을 번호 켜고 끄기. [from] = graph · top · pad */
    fun toggleInclude(n: Int, from: String) {
        if (_ui.value.phase == DrawPhase.Running) return
        val c = _ui.value.condition
        val on = n !in c.include
        if (on) analytics.log(AnalyticsEvent.GOSU_NUMBER_SELECT, mapOf(Param.MODE to Value.INCLUDE, Param.FROM to from))
        setCondition(c.copy(include = if (on) c.include + n else c.include - n, exclude = c.exclude - n))
    }

    fun toggleExclude(n: Int) {
        val c = _ui.value.condition
        val on = n !in c.exclude
        if (on) analytics.log(AnalyticsEvent.GOSU_NUMBER_SELECT, mapOf(Param.MODE to Value.EXCLUDE, Param.FROM to Value.PAD))
        setCondition(c.copy(exclude = if (on) c.exclude + n else c.exclude - n, include = c.include - n))
    }

    fun onPad(n: Int) = if (_ui.value.padMode == PadMode.Include) toggleInclude(n, Value.PAD) else toggleExclude(n)

    fun setOdd(v: Int) = pick(GosuCondition.KIND_ODD_EVEN, v == _ui.value.top.oddCount, _ui.value.condition.oddCount == v) { c, on -> c.copy(oddCount = if (on) v else null) }
    fun setHigh(v: Int) = pick(GosuCondition.KIND_HIGH_LOW, v == _ui.value.top.highCount, _ui.value.condition.highCount == v) { c, on -> c.copy(highCount = if (on) v else null) }
    fun setSum(v: SumRange) = pick(GosuCondition.KIND_SUM_RANGE, v == _ui.value.top.sumRange, _ui.value.condition.sumRange == v) { c, on -> c.copy(sumRange = if (on) v else null) }

    fun setAc(v: AcLevel) = pick(GosuCondition.KIND_AC_MIN, false, _ui.value.condition.acLevel == v) { c, on -> c.copy(acLevel = if (on) v else null) }
    fun setConsecutive(v: Int) = pick(GosuCondition.KIND_CONSECUTIVE, false, _ui.value.condition.consecutiveMax == v) { c, on -> c.copy(consecutiveMax = if (on) v else null) }

    /** 하나만 고른다. 고른 칩을 다시 누르면 끈다 */
    private fun pick(kind: String, isTop: Boolean, alreadyOn: Boolean, apply: (GosuCondition, Boolean) -> GosuCondition) {
        if (_ui.value.phase == DrawPhase.Running) return
        val on = !alreadyOn
        if (on) analytics.log(AnalyticsEvent.GOSU_CONDITION_SET, mapOf(Param.CONDITION to kind, Param.IS_TOP to isTop))
        setCondition(apply(_ui.value.condition, on))
    }

    fun removeChip(kind: String) {
        analytics.log(AnalyticsEvent.GOSU_CONDITION_REMOVE, mapOf(Param.CONDITION to kind))
        setCondition(_ui.value.condition.without(kind))
    }

    fun resetAll() {
        analytics.log(AnalyticsEvent.GOSU_RESET_CLICK, emptyMap())
        setCondition(GosuCondition())
    }

    private fun setCondition(c: GosuCondition) {
        _ui.update { it.copy(condition = c) }
        viewModelScope.launch { user.saveGosuCondition(c) }
    }

    private fun conditionsParam(c: GosuCondition) = c.kinds().joinToString(",").ifEmpty { Value.NONE }

    /** 광고 전에 부를 수 있는지 미리 본다. 안 되면 안내를 띄우고 false */
    fun precheck(): Boolean {
        val c = _ui.value.condition
        if (!NumberGenerator.isPossible(c)) {
            analytics.log(AnalyticsEvent.GOSU_DRAW_IMPOSSIBLE, mapOf(Param.CONDITIONS to conditionsParam(c)))
            _ui.update { it.copy(notice = GosuNotice.Impossible) }
            return false
        }
        return true
    }

    fun dismissNotice() = _ui.update { it.copy(notice = null) }

    /** 광고 뒤 실제 추첨. 화면이 맨 위로 올라간 뒤 부른다 */
    fun run() {
        if (_ui.value.phase == DrawPhase.Running) return
        val c = _ui.value.condition
        analytics.log(
            AnalyticsEvent.GOSU_DRAW_START,
            mapOf(Param.CONDITIONS to conditionsParam(c), Param.INCLUDE_COUNT to c.include.size, Param.EXCLUDE_COUNT to c.exclude.size),
        )
        job?.cancel()
        job = viewModelScope.launch {
            // 재시도(최대 10,000번)는 화면 밖에서(draw.md 3절)
            val result = withContext(Dispatchers.Default) { NumberGenerator.gosu(c) }
            val games = when (result) {
                is GosuDrawResult.Success -> result.games
                GosuDrawResult.Impossible -> { notice(GosuNotice.Impossible, AnalyticsEvent.GOSU_DRAW_IMPOSSIBLE, c); return@launch }
                GosuDrawResult.NotFound -> { notice(GosuNotice.NotFound, AnalyticsEvent.GOSU_DRAW_NOT_FOUND, c); return@launch }
            }
            _ui.update {
                it.copy(phase = DrawPhase.Running, drawnCondition = c, games = games, shown = List(5) { 0 }, hit = emptySet(), saved = false, wave = 0f)
            }
            delay(300)
            // 막대 45개가 한 번 출렁인다(1.1초)
            val t0 = System.nanoTime()
            while (true) {
                val e = (System.nanoTime() - t0) / 1e9f
                if (e >= 1.1f) break
                _ui.update { it.copy(wave = e) }
                delay(16)
            }
            _ui.update { it.copy(wave = null) }
            // A 게임 번호 막대가 차례로 초록이 되며 공이 나온다
            games[0].forEachIndexed { k, n ->
                _ui.update { s -> s.copy(hit = s.hit + n, shown = s.shown.toMutableList().also { it[0] = k + 1 }) }
                delay(300)
            }
            for (i in 1 until games.size) {
                _ui.update { s -> s.copy(shown = s.shown.toMutableList().also { it[i] = 6 }) }
                delay(220)
            }
            _ui.update { it.copy(phase = DrawPhase.Done) }
            user.addDraw()
        }
    }

    private fun notice(n: GosuNotice, event: String, c: GosuCondition) {
        analytics.log(event, mapOf(Param.CONDITIONS to conditionsParam(c)))
        _ui.update { it.copy(notice = n) }
    }

    fun skip() {
        if (_ui.value.phase != DrawPhase.Running || _ui.value.games.isEmpty()) return
        analytics.log(AnalyticsEvent.DRAW_SKIP, typeParam)
        job?.cancel()
        _ui.update { it.copy(phase = DrawPhase.Done, wave = null, shown = List(5) { 6 }, hit = it.games[0].toSet()) }
        viewModelScope.launch { user.addDraw() }
    }

    fun again() {
        analytics.log(AnalyticsEvent.RESULT_AGAIN_CLICK, typeParam)
        job?.cancel()
        _ui.update { it.copy(phase = DrawPhase.Idle, games = emptyList(), hit = emptySet(), wave = null, saved = false) }
    }

    fun save() {
        val s = _ui.value
        if (s.saved || s.phase != DrawPhase.Done) return
        _ui.update { it.copy(saved = true) }
        analytics.log(AnalyticsEvent.RESULT_SAVE, typeParam)
        viewModelScope.launch { lotto.saveRecord(DrawKind.GOSU, s.drawnCondition.summary(), s.games) }
    }

    fun shareText(packageName: String): String = with(_ui.value) {
        TextFormat.shareText(DrawKind.GOSU, drawnCondition.summary(), games, packageName)
    }

    fun logCopy() = analytics.log(AnalyticsEvent.RESULT_COPY, typeParam)
    fun logShare() = analytics.log(AnalyticsEvent.RESULT_SHARE, typeParam)

    private val typeParam = mapOf(Param.TYPE to DrawKind.GOSU.eventValue)
}
