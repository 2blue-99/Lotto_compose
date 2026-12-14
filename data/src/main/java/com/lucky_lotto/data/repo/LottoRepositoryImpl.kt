package com.lucky_lotto.data.repo

import com.lucky_lotto.data.local.dao.LottoRecodeDao
import com.lucky_lotto.data.local.dao.LottoRoundDao
import com.lucky_lotto.data.local.entity.LottoRecodeEntity
import com.lucky_lotto.data.local.entity.LottoRoundEntity
import com.lucky_lotto.data.remote.datasource.LottoDataSourceImpl
import com.lucky_lotto.data.util.Utils.toRecords
import com.lucky_lotto.domain.lotto.DrawKind
import com.lucky_lotto.domain.lotto.DrawRecord
import com.lucky_lotto.domain.lotto.LottoMath
import com.lucky_lotto.domain.lotto.NumberCounts
import com.lucky_lotto.domain.lotto.Round
import com.lucky_lotto.domain.lotto.RoundCalendar
import com.lucky_lotto.domain.repository.LottoRepository
import com.lucky_lotto.domain.type.RangeType
import com.lucky_lotto.domain.util.APIResponseState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LottoRepositoryImpl @Inject constructor(
    private val lottoRoundDao: LottoRoundDao,
    private val lottoRecodeDao: LottoRecodeDao,
    private val lottoDataSource: LottoDataSourceImpl,
) : LottoRepository {
    private val updateLock = Mutex()

    override fun rounds(): Flow<List<Round>> = lottoRoundDao.observeAll().map { list -> list.map { it.toDomain() } }

    /**
     * 빠진 회차를 받는다. 최신 회차는 한국 시간 기준(0016), 저장된 회차는 회차 번호로 판단(0009).
     */
    override suspend fun updateRounds(): Result<Unit> = updateLock.withLock {
        runCatching {
            val latest = RoundCalendar.latestRound()
            val have = lottoRoundDao.numbers().toHashSet()
            val missing = (1..latest).filter { it !in have }.toMutableList()
            Timber.d("빠진 회차 ${missing.size}개, 최신 $latest")
            val received = mutableListOf<LottoRoundEntity>()
            try {
                while (missing.isNotEmpty()) {
                    val round = missing.first()
                    // 5회 이상 밀렸으면 한 번에 앞뒤 회차를 함께 받는다(1.2와 같음)
                    val target = if (round + 5 <= latest) round + 5 else round
                    when (val res = lottoDataSource.requestLottoData(target.toString())) {
                        is APIResponseState.Success -> {
                            val got = res.body.filter { it.drawNumber in missing }.map { it.toLottoRoundEntity() }
                            received += got
                            missing.removeAll(got.map { it.drawNumber }.toSet())
                            // 응답에 없으면 이번에는 건너뛴다(다음 실행 때 다시 받음)
                            missing.remove(round)
                        }
                        else -> error("회차 받기 실패: $res")
                    }
                }
            } finally {
                if (received.isNotEmpty()) lottoRoundDao.upsert(received)
            }
        }.onFailure { Timber.e(it) }
    }

    override suspend fun round(no: Int): Round? = lottoRoundDao.byNumber(no)?.toDomain()

    override suspend fun numberCounts(range: RangeType): NumberCounts {
        val list = lottoRoundDao.since(range.monthValue?.let { RoundCalendar.monthsAgo(it) } ?: "")
        val counts = IntArray(LottoMath.MAX)
        list.forEach { r -> r.numbers.forEach { counts[it - 1]++ } }
        return NumberCounts(counts.toList(), list.size)
    }

    override suspend fun allWinningNumbers(): List<List<Int>> = lottoRoundDao.all().map { it.numbers }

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
}
