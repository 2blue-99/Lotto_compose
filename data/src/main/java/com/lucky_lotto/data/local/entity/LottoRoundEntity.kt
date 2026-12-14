package com.lucky_lotto.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.lucky_lotto.domain.lotto.Round
import com.lucky_lotto.domain.lotto.RoundCheck

/** 회차. DB v2 부터 회차 번호가 고유 키(같은 회차가 두 줄 생기지 않음, 0009) */
@Entity(tableName = "lotto_round", indices = [Index(value = ["drawNumber"], unique = true)])
data class LottoRoundEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val drawNumber: Int, // 회차 번호
    val drawDate: String, // 추첨일 yyyy-MM-dd
    val totalSellAmount: Long, // 총 판매 금액
    val firstWinTotalAmount: Long, // 1등 총 당첨금
    val firstWinCount: Int, // 1등 당첨자 수
    val firstWinPerAmount: Long, // 1등 1명당 당첨금
    val drwtNo1: Int,
    val drwtNo2: Int,
    val drwtNo3: Int,
    val drwtNo4: Int,
    val drwtNo5: Int,
    val drwtNo6: Int,
    val bnusNo: Int,
) {
    val numbers: List<Int> get() = listOf(drwtNo1, drwtNo2, drwtNo3, drwtNo4, drwtNo5, drwtNo6).sorted()

    /** 화면 · 통계에 써도 되는 번호인지(0037) */
    val usable: Boolean get() = RoundCheck.validNumbers(numbers, bnusNo)

    /** 다시 받지 않아도 되는지(0037) */
    val complete: Boolean get() = RoundCheck.of(drawDate, numbers, bnusNo, firstWinCount, totalSellAmount) == RoundCheck.Ok

    fun toDomain(): Round = Round(
        no = drawNumber,
        date = drawDate,
        numbers = numbers,
        bonus = bnusNo,
        totalSales = totalSellAmount,
        firstPrizeTotal = firstWinTotalAmount,
        firstWinners = firstWinCount,
        firstPrizeEach = firstWinPerAmount,
    )
}
