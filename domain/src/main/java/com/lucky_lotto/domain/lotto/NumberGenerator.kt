package com.lucky_lotto.domain.lotto

import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

sealed interface GosuDrawResult {
    data class Success(val games: List<List<Int>>) : GosuDrawResult
    /** 뽑기 전에 알 수 있는 불가능한 조합 */
    data object Impossible : GosuDrawResult
    /** 게임마다 10,000번 안에 못 찾음 */
    data object NotFound : GosuDrawResult
}

object NumberGenerator {
    const val MAX_TRY = 10_000

    /**
     * 행운 추첨: 키워드 글자 코드의 합 ⊕ 매번 바뀌는 값 ⊕ 현재 시각(0005 — 같은 키워드라도 매번 다름)
     */
    fun lucky(keyword: String, random: Random = Random(KeywordSeed.make(keyword))): List<List<Int>> =
        List(LottoMath.GAMES) { pick(random, emptySet(), emptySet()) }

    fun gosu(condition: GosuCondition, random: Random = Random.Default, maxTry: Int = MAX_TRY): GosuDrawResult {
        if (!isPossible(condition)) return GosuDrawResult.Impossible
        val games = mutableListOf<List<Int>>()
        repeat(LottoMath.GAMES) {
            var found: List<Int>? = null
            for (t in 0 until maxTry) {
                val g = pick(random, condition.include, condition.exclude)
                if (condition.matches(g)) { found = g; break }
            }
            games += found ?: return GosuDrawResult.NotFound
        }
        return GosuDrawResult.Success(games)
    }

    /** 뽑기 전에 알 수 있는 불가능한 조합인지 */
    fun isPossible(c: GosuCondition): Boolean {
        val inc = c.include
        if (inc.size > LottoMath.PICK) return false
        if (inc.any { it in c.exclude }) return false
        val free = LottoMath.ALL.filter { it !in inc && it !in c.exclude }
        val need = LottoMath.PICK - inc.size
        if (free.size < need) return false
        c.oddCount?.let { odd ->
            val incOdd = inc.count { it % 2 == 1 }
            val incEven = inc.size - incOdd
            if (incOdd > odd || incEven > LottoMath.PICK - odd) return false
            if (free.count { it % 2 == 1 } < odd - incOdd) return false
            if (free.count { it % 2 == 0 } < (LottoMath.PICK - odd) - incEven) return false
        }
        c.highCount?.let { high ->
            val incHigh = inc.count { it >= LottoMath.HIGH_FROM }
            val incLow = inc.size - incHigh
            if (incHigh > high || incLow > LottoMath.PICK - high) return false
            if (free.count { it >= LottoMath.HIGH_FROM } < high - incHigh) return false
            if (free.count { it < LottoMath.HIGH_FROM } < (LottoMath.PICK - high) - incLow) return false
        }
        c.sumRange?.let { r ->
            val minSum = inc.sum() + free.take(need).sum()
            val maxSum = inc.sum() + free.takeLast(need).sum()
            if (minSum > r.range.last || maxSum < r.range.first) return false
        }
        c.consecutiveMax?.let { max ->
            if (LottoMath.consecutive(inc.toList()) > max) return false
        }
        if (inc.size == LottoMath.PICK && !c.matches(inc.toList())) return false
        return true
    }

    private fun pick(random: Random, include: Set<Int>, exclude: Set<Int>): List<Int> {
        val set = LinkedHashSet(include)
        while (set.size < LottoMath.PICK) {
            val n = random.nextInt(LottoMath.MIN, LottoMath.MAX + 1)
            if (n !in exclude) set.add(n)
        }
        return set.sorted()
    }
}

/** 1.2와 같은 키워드 기준값 */
object KeywordSeed {
    private val uniquifier = AtomicLong(8682522807148012L)

    fun make(keyword: String, nanoTime: Long = System.nanoTime()): Long {
        val codeSum = keyword.sumOf { it.code }.toLong()
        return next() xor nanoTime xor codeSum
    }

    private fun next(): Long {
        while (true) {
            val current = uniquifier.get()
            val next = current * 1181783497276652981L
            if (uniquifier.compareAndSet(current, next)) return next
        }
    }
}
