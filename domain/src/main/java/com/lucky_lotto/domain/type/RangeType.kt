package com.lucky_lotto.domain.type

/** 고수 추첨 막대그래프 기간 */
enum class RangeType(
    val monthText: String,
    val monthValue: Int,
    /** 이벤트 값 */
    val eventValue: String,
) {
    THREE_MONTH("3개월", 3, "3m"),
    SIX_MONTH("6개월", 6, "6m"),
    ONE_YEAR("1년", 12, "1y"),
    THREE_YEAR("3년", 36, "3y"),
    TEN_YEAR("10년", 120, "10y");

    companion object {
        val DEFAULT = ONE_YEAR
    }
}
