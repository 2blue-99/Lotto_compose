package com.lucky_lotto.data.repo

import com.google.gson.GsonBuilder
import com.lucky_lotto.data.local.dao.LottoRecodeDao
import com.lucky_lotto.data.local.dao.LottoRoundDao
import com.lucky_lotto.data.local.entity.LottoRecodeEntity
import com.lucky_lotto.data.local.entity.LottoRoundEntity
import com.lucky_lotto.data.remote.datasource.LottoDataSource
import com.lucky_lotto.data.remote.datasource.LottoDataSourceImpl
import com.lucky_lotto.data.remote.model.LottoApiResponse
import com.lucky_lotto.data.remote.model.StoreApiResponse
import com.lucky_lotto.domain.lotto.RoundCalendar
import com.lucky_lotto.domain.repository.AnalyticsRepository
import com.lucky_lotto.domain.repository.NetworkMonitor
import com.lucky_lotto.domain.type.RangeType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.net.SocketTimeoutException

/** 동행복권이 평소와 다른 값을 줄 때(0037) */
class LottoRepositoryImplTest {
    private val latest = RoundCalendar.latestRound()
    private val gson = GsonBuilder().setLenient().create()

    private class FakeRoundDao(start: List<LottoRoundEntity>) : LottoRoundDao {
        val rows = MutableStateFlow(start.associateBy { it.drawNumber }.toSortedMap().toMap())
        override fun observeAll(): Flow<List<LottoRoundEntity>> = rows.map { it.values.toList() }
        override suspend fun all() = rows.value.values.toList()
        override suspend fun since(date: String) = all().filter { it.drawDate >= date }
        override suspend fun byNumber(no: Int) = rows.value[no]
        override suspend fun upsert(list: List<LottoRoundEntity>) { rows.value = (rows.value + list.associateBy { it.drawNumber }).toSortedMap().toMap() }
    }

    private object NoRecords : LottoRecodeDao {
        override fun observeAll(): Flow<List<LottoRecodeEntity>> = flowOf(emptyList())
        override suspend fun insert(list: List<LottoRecodeEntity>) = Unit
        override suspend fun deleteGroup(date: String) = Unit
    }

    private inner class FakeApi(var answer: (Int) -> Response<LottoApiResponse>) : LottoDataSource {
        val asked = mutableListOf<Int>()
        override suspend fun requestLottoData(searchMethod: String, round: String): Response<LottoApiResponse> {
            asked += round.toInt(); return answer(round.toInt())
        }
        override suspend fun requestWinnerStores(rank: Int, round: Int): Response<StoreApiResponse> = error("쓰지 않음")
    }

    private val events = mutableListOf<Pair<Any?, Any?>>()
    private val analytics = object : AnalyticsRepository {
        override fun log(event: String, params: Map<String, Any>) { events += params["reason"] to params["round"] }
        override fun screen(name: String) = Unit
    }

    private fun row(no: Int, n: String = "1,2,3,4,5,6", bonus: String = "7", winners: Int = 10, sales: Long = 1000) = n.split(",").let { b ->
        """{"ltEpsd":$no,"ltRflYmd":"${RoundCalendar.isoDate(RoundCalendar.drawTimeOf(no)).replace("-", "")}","rlvtEpsdSumNtslAmt":$sales,"rnk1SumWnAmt":1,"rnk1WnNope":$winners,"rnk1WnAmt":1,""" +
            b.mapIndexed { i, v -> "\"tm${i + 1}WnNo\":$v" }.joinToString(",") + ""","bnsWnNo":$bonus}"""
    }

    private fun ok(vararg rows: String) = Response.success(gson.fromJson("""{"data":{"list":[${rows.joinToString(",")}]}}""", LottoApiResponse::class.java))

    private fun stored(no: Int, vararg n: Int = intArrayOf(1, 2, 3, 4, 5, 6)) = LottoRoundEntity(
        no, no, RoundCalendar.isoDate(RoundCalendar.drawTimeOf(no)), 1000, 1, 10, 1, n[0], n[1], n[2], n[3], n[4], n[5], if (n[0] == 0) 0 else 7,
    )

    private fun repo(dao: LottoRoundDao, api: LottoDataSource, online: Boolean = true) = LottoRepositoryImpl(
        dao, NoRecords, LottoDataSourceImpl(api), object : NetworkMonitor { override val isOnline = flowOf(online) }, analytics,
    )

    @Test fun `밀린 회차를 빠짐없이 받는다`() = runBlocking {
        val dao = FakeRoundDao((1..latest - 23).map { stored(it) })
        // 실제 서버처럼 둘레 10회를 준다
        val api = FakeApi { t -> val top = minOf(t + 4, latest); ok(*(top downTo top - 9).map { row(it) }.toTypedArray()) }
        assertTrue(repo(dao, api).updateRounds().isSuccess)
        assertEquals((1..latest).toList(), dao.rows.value.keys.toList())
        assertTrue("요청 ${api.asked.size}번", api.asked.size <= 4)
        assertTrue(events.isEmpty())
    }

    @Test fun `빠진 회차가 없으면 서버에 묻지 않는다`() = runBlocking {
        val api = FakeApi { error("물으면 안 됨") }
        assertTrue(repo(FakeRoundDao((1..latest).map { stored(it) }), api).updateRounds().isSuccess)
        assertTrue(api.asked.isEmpty())
    }

    @Test fun `번호가 빈 회차는 저장하지 않고 나중에 온전한 값이 오면 받는다`() = runBlocking {
        val dao = FakeRoundDao((1 until latest).map { stored(it) })
        val api = FakeApi { ok(row(latest, "null,null,null,null,null,null", "null", 0, 0)) }
        val repo = repo(dao, api)
        repo.updateRounds()
        assertNull(dao.byNumber(latest))
        api.answer = { ok(row(latest)) }
        repo.updateRounds()
        assertEquals(listOf(1, 2, 3, 4, 5, 6), repo.round(latest)?.numbers)
    }

    @Test fun `집계 전 회차는 저장하지 않는다`() = runBlocking {
        val dao = FakeRoundDao((1 until latest).map { stored(it) })
        repo(dao, FakeApi { ok(row(latest, winners = 0, sales = 0)) }).updateRounds()
        assertNull(dao.byNumber(latest))
    }

    @Test fun `이미 0으로 저장된 회차는 쓰지 않고 다시 받는다`() = runBlocking {
        val dao = FakeRoundDao((1 until latest).map { stored(it) } + stored(latest, 0, 0, 0, 0, 0, 0))
        val api = FakeApi { throw SocketTimeoutException() }
        val repo = repo(dao, api)
        repo.updateRounds()
        // 받기 전에도 앱이 꺼지지 않고, 그 회차만 빠진다
        assertEquals(latest - 1, repo.numberCounts(RangeType.DEFAULT).let { repo.rounds().first().size })
        assertNull(repo.round(latest))
        assertEquals(latest - 1, repo.allWinningNumbers().size)
        api.answer = { ok(row(latest)) }
        repo.updateRounds()
        assertEquals(latest, repo.rounds().first().size)
    }

    @Test fun `실패 이유를 나누어 한 번씩만 남긴다`() = runBlocking {
        fun run(times: Int = 2, online: Boolean = true, a: (Int) -> Response<LottoApiResponse>): List<Pair<Any?, Any?>> = runBlocking {
            events.clear()
            val r = repo(FakeRoundDao((1 until latest).map { stored(it) }), FakeApi(a), online)
            repeat(times) { r.updateRounds() }
            events.toList()
        }
        assertEquals(listOf("network" to latest), run { throw SocketTimeoutException() })
        assertEquals(emptyList<Any>(), run(online = false) { throw SocketTimeoutException() })
        assertEquals(listOf("server" to latest), run { Response.error(500, "".toResponseBody()) })
        assertEquals(listOf("format" to latest), run { Response.success(gson.fromJson("<html>점검 중</html>", LottoApiResponse::class.java)) })
        assertEquals(listOf("format" to latest), run { Response.success(gson.fromJson("""{"data":null}""", LottoApiResponse::class.java)) })
        assertEquals(listOf("bad_value" to latest), run { ok(row(latest, "1,1,3,4,5,6")) })
    }

    @Test fun `하루가 지나도 없는 회차만 missing 으로 남긴다`() = runBlocking {
        // 지난주 회차가 응답에서 빠진 경우
        val dao = FakeRoundDao((1..latest).filter { it != latest - 1 }.map { stored(it) })
        repo(dao, FakeApi { ok() }).updateRounds()
        assertEquals(listOf<Pair<Any?, Any?>>("missing" to latest - 1), events)
    }
}
