package com.lucky_lotto.domain.lotto

/**
 * 번호 6개로 계산하는 지표. 화면은 이 값을 그대로 보여 준다(화면에서 계산하지 않음).
 */
data class GameStats(
    val sum: Int,
    val odd: Int,
    val high: Int,
    val ac: Int,
    val consecutive: Int,
) {
    val even: Int get() = LottoMath.PICK - odd
    val low: Int get() = LottoMath.PICK - high
    /** 홀:짝, 예 "3:3" */
    val oddEvenText: String get() = "$odd:$even"
    /** 고:저, 예 "2:4" */
    val highLowText: String get() = "$high:$low"
}

object LottoMath {
    const val MIN = 1
    const val MAX = 45
    const val PICK = 6
    const val GAMES = 5
    /** 23 이상이 「고」, 22 이하가 「저」 */
    const val HIGH_FROM = 23

    val ALL: List<Int> = (MIN..MAX).toList()

    fun stats(numbers: List<Int>): GameStats {
        val sorted = numbers.sorted()
        return GameStats(
            sum = sorted.sum(),
            odd = sorted.count { it % 2 == 1 },
            high = sorted.count { it >= HIGH_FROM },
            ac = ac(sorted),
            consecutive = consecutive(sorted),
        )
    }

    /** 두 번호씩 짝지은 차이값 중 서로 다른 값의 개수 - 5 */
    fun ac(numbers: List<Int>): Int {
        val diffs = HashSet<Int>()
        for (i in numbers.indices) for (j in i + 1 until numbers.size) {
            diffs.add(kotlin.math.abs(numbers[j] - numbers[i]))
        }
        return diffs.size - (numbers.size - 1)
    }

    /** 1 차이로 이어진 번호 쌍의 개수 */
    fun consecutive(numbers: List<Int>): Int {
        val sorted = numbers.sorted()
        return (1 until sorted.size).count { sorted[it] - sorted[it - 1] == 1 }
    }

    /** 번호 구간(공 색 구간) 0~4 */
    fun zone(number: Int): Int = when (number) {
        in 1..10 -> 0
        in 11..20 -> 1
        in 21..30 -> 2
        in 31..40 -> 3
        else -> 4
    }

    /** 1등 · 2등 … 5등, 낙첨은 0 */
    fun rank(game: List<Int>, win: List<Int>, bonus: Int): Int {
        val match = game.count { it in win }
        return when {
            match == 6 -> 1
            match == 5 && bonus in game -> 2
            match == 5 -> 3
            match == 4 -> 4
            match == 3 -> 5
            else -> 0
        }
    }
}
