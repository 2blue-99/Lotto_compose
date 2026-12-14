package com.lucky_lotto.data.remote.model

import com.lucky_lotto.data.local.entity.LottoRoundEntity
import com.google.gson.annotations.SerializedName
import com.lucky_lotto.domain.lotto.RoundCalendar
import com.lucky_lotto.domain.lotto.RoundCheck

data class LottoApiResponse(
    @SerializedName("resultCode")
    val resultCode: String?,

    @SerializedName("resultMessage")
    val resultMessage: String?,

    @SerializedName("data")
    val data: LottoApiData?
)

data class LottoApiData(
    @SerializedName("list")
    val list: List<LottoResponse>
)

data class LottoResponse(
    @SerializedName("ltEpsd")
    val drawNumber: Int, // 회차 번호

    @SerializedName("ltRflYmd")
    val drawDate: String?, // 추첨일 (yyyyMMdd). 값이 비어 올 수 있다

    @SerializedName("rlvtEpsdSumNtslAmt")
    val totalSellAmount: Long, // 총 판매 금액

    @SerializedName("rnk1SumWnAmt")
    val firstWinTotalAmount: Long, // 1등 총 당첨금

    @SerializedName("rnk1WnNope")
    val firstWinCount: Int, // 1등 당첨자 수

    @SerializedName("rnk1WnAmt")
    val firstWinPerAmount: Long, // 1등 1명당 당첨금

    @SerializedName("tm1WnNo")
    val drwtNo1: Int,

    @SerializedName("tm2WnNo")
    val drwtNo2: Int,

    @SerializedName("tm3WnNo")
    val drwtNo3: Int,

    @SerializedName("tm4WnNo")
    val drwtNo4: Int,

    @SerializedName("tm5WnNo")
    val drwtNo5: Int,

    @SerializedName("tm6WnNo")
    val drwtNo6: Int,

    @SerializedName("bnsWnNo")
    val bnusNo: Int,
) {
    /** 저장해도 되는 값인지(0037) */
    fun check(): RoundCheck = RoundCheck.of(
        drawDate, listOf(drwtNo1, drwtNo2, drwtNo3, drwtNo4, drwtNo5, drwtNo6), bnusNo, firstWinCount, totalSellAmount,
    )

    /** [check] 를 통과한 값만 바꾼다 */
    fun toLottoRoundEntity(): LottoRoundEntity {
        // DB 날짜 비교를 위해 "yyyy-MM-dd" 형식으로 정규화
        // 신 API: "20260321" → "2026-03-21" / 구 API: "2026-03-21" → 그대로
        val normalizedDate = RoundCalendar.normalize(drawDate.orEmpty())
        return LottoRoundEntity(
            id = 0,
            drawNumber = drawNumber,
            drawDate = normalizedDate,
            totalSellAmount = totalSellAmount,
            firstWinTotalAmount = firstWinTotalAmount,
            firstWinCount = firstWinCount,
            firstWinPerAmount = firstWinPerAmount,
            drwtNo1 = drwtNo1,
            drwtNo2 = drwtNo2,
            drwtNo3 = drwtNo3,
            drwtNo4 = drwtNo4,
            drwtNo5 = drwtNo5,
            drwtNo6 = drwtNo6,
            bnusNo = bnusNo
        )
    }
}
