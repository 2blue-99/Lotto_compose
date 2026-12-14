package com.lucky_lotto.data.repo

import com.google.gson.stream.MalformedJsonException
import com.lucky_lotto.data.local.dao.LottoRecodeDao
import com.lucky_lotto.data.local.dao.LottoRoundDao
import com.lucky_lotto.data.local.entity.LottoRecodeEntity
import com.lucky_lotto.data.local.entity.LottoRoundEntity
import com.lucky_lotto.data.remote.datasource.LottoDataSourceImpl
import com.lucky_lotto.data.remote.model.LottoResponse
import com.lucky_lotto.data.util.Utils.toRecords
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Param
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Value
import com.lucky_lotto.domain.lotto.DrawKind
import com.lucky_lotto.domain.lotto.DrawRecord
import com.lucky_lotto.domain.lotto.LottoMath
import com.lucky_lotto.domain.lotto.NumberCounts
import com.lucky_lotto.domain.lotto.Round
import com.lucky_lotto.domain.lotto.RoundCalendar
import com.lucky_lotto.domain.lotto.RoundCheck
import com.lucky_lotto.domain.repository.AnalyticsRepository
import com.lucky_lotto.domain.repository.LottoRepository
import com.lucky_lotto.domain.repository.NetworkMonitor
import com.lucky_lotto.domain.type.RangeType
import com.lucky_lotto.domain.util.APIResponseState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LottoRepositoryImpl @Inject constructor(
    private val lottoRoundDao: LottoRoundDao,
    private val lottoRecodeDao: LottoRecodeDao,
    private val lottoDataSource: LottoDataSourceImpl,
    private val network: NetworkMonitor,
    private val analytics: AnalyticsRepository,
) : LottoRepository {
    private val updateLock = Mutex()
    private val reported = mutableSetOf<String>()

    override fun rounds(): Flow<List<Round>> = lottoRoundDao.observeAll().map { list -> list.filter { it.usable }.map { it.toDomain() } }

    /**
     * 빠진 회차를 받는다. 최신 회차는 한국 시간 기준(0016), 저장된 회차는 회차 번호로 판단(0009).
     * 값이 온전하지 않은 회차는 저장하지 않고, 이미 저장돼 있으면 다시 받는다(0037).
     */
    override suspend fun updateRounds(): Result<Unit> = updateLock.withLock {
        try {
            receiveMissing()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e)
            Result.failure(e)
        }
    }

    private suspend fun receiveMissing() {
        val latest = RoundCalendar.latestRound()
        val have = lottoRoundDao.all().filter { it.complete }.map { it.drawNumber }.toHashSet()
        val missing = (1..latest).filterTo(linkedSetOf()) { it !in have }
        Timber.d("빠진 회차 ${missing.size}개, 최신 $latest")
        val received = mutableListOf<LottoRoundEntity>()
        try {
            while (missing.isNotEmpty()) {
                val round = missing.first()
                // 5회 이상 밀렸으면 한 번에 앞뒤 회차를 함께 받는다(1.2와 같음)
                val rows = request(if (round + 5 <= latest) round + 5 else round, round).filter { it.drawNumber in missing }
                val good = rows.filter { it.check() == RoundCheck.Ok }
                received += good.map { it.toLottoRoundEntity() }
                missing.removeAll(good.map { it.drawNumber }.toSet())
                // 온전한 값이 없으면 이번에는 건너뛴다(다음에 다시 받음)
                if (missing.remove(round)) {
                    if (rows.any { it.drawNumber == round && it.check() == RoundCheck.Bad }) reportFail(Value.BAD_VALUE, round)
                    else if (System.currentTimeMillis() > RoundCalendar.drawTimeOf(round) + DAY_MS) reportFail(Value.MISSING, round)
                }
            }
        } finally {
            if (received.isNotEmpty()) withContext(NonCancellable) { lottoRoundDao.upsert(received) }
        }
    }

    /** [target] 둘레 회차를 받는다. 실패하면 이유를 남기고 던진다. [round] = 지금 찾는 회차 */
    private suspend fun request(target: Int, round: Int): List<LottoResponse> {
        val res = try {
            lottoDataSource.requestLottoData(target.toString())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportFail(if (e is IOException && e !is MalformedJsonException) Value.NETWORK else Value.FORMAT, round)
            throw e
        }
        if (res is APIResponseState.Success) return res.body
        reportFail(if (res is APIResponseState.Failure) Value.SERVER else Value.FORMAT, round)
        error("회차 받기 실패: $res")
    }

    /** 인터넷이 되는데도 못 받은 것만, 앱을 켠 동안 이유마다 한 번(0037) */
    private suspend fun reportFail(reason: String, round: Int) {
        if (reason in reported || !network.isOnline.first()) return
        reported += reason
        analytics.log(AnalyticsEvent.ROUND_UPDATE_FAIL, mapOf(Param.REASON to reason, Param.ROUND to round))
    }

    override suspend fun round(no: Int): Round? = lottoRoundDao.byNumber(no)?.takeIf { it.usable }?.toDomain()

    override suspend fun numberCounts(range: RangeType): NumberCounts {
        val list = lottoRoundDao.since(range.monthValue?.let { RoundCalendar.monthsAgo(it) } ?: "").filter { it.usable }
        val counts = IntArray(LottoMath.MAX)
        list.forEach { r -> r.numbers.forEach { counts[it - 1]++ } }
        return NumberCounts(counts.toList(), list.size)
    }

    override suspend fun allWinningNumbers(): List<List<Int>> = lottoRoundDao.all().filter { it.usable }.map { it.numbers }

    override fun records(): Flow<List<DrawRecord>> = lottoRecodeDao.observeAll().map { it.toRecords() }

    override suspend fun saveRecord(kind: DrawKind, label: String, games: List<List<Int>>) {
        val time = RoundCalendar.recordTime()
        lottoRecodeDao.insert(games.mapIndexed { i, g ->
            val s = LottoMath.stats(g)
            LottoRecodeEntity(
                id = 0,
                drawType = kind.dbValue,
                drawData = label,
                saveDate = time,
                sequence = "ABCDE"[i].toString(),
                sum = s.sum.toString(),
                oddEndEvent = s.oddEvenText,
                highEndLow = s.highLowText,
                drwtNo1 = g[0].toString(), drwtNo2 = g[1].toString(), drwtNo3 = g[2].toString(),
                drwtNo4 = g[3].toString(), drwtNo5 = g[4].toString(), drwtNo6 = g[5].toString(),
            )
        })
    }

    override suspend fun deleteRecord(savedAt: String) = lottoRecodeDao.deleteGroup(savedAt)

    private companion object {
        const val DAY_MS = 24L * 60 * 60 * 1000
    }
}
