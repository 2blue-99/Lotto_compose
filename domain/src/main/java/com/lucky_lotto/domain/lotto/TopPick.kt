package com.lucky_lotto.domain.lotto

/**
 * 「1등 최다」: 고수 추첨 홀짝 · 고저 · 총합 칩 중, 1회~최신 1등 번호에서 가장 많이 나온 칩 하나(0016).
 */
data class TopPicks(
    val oddCount: Int? = null,
    val highCount: Int? = null,
    val sumRange: SumRange? = null,
)

object TopPick {
    fun of(winningNumbers: List<List<Int>>): TopPicks {
        if (winningNumbers.isEmpty()) return TopPicks()
        val stats = winningNumbers.map { LottoMath.stats(it) }
        fun <T> best(options: List<T>, key: (GameStats) -> T): T? =
            options.maxByOrNull { o -> stats.count { key(it) == o } }
        return TopPicks(
            oddCount = best(GosuCondition.ODD_OPTIONS) { it.odd },
            highCount = best(GosuCondition.HIGH_OPTIONS) { it.high },
            sumRange = best(SumRange.entries) { SumRange.of(it.sum) },
        )
    }
}
