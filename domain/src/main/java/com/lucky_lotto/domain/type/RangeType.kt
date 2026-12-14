package com.lucky_lotto.domain.type

/** 고수 추첨 막대그래프 기간 */
enum class RangeType(
    val monthText: String,
    /** 최근 몇 개월. null 이면 1회부터 지금까지 전체(0034) */
    val monthValue: Int?,
    /** 이벤트 값 */
    val eventValue: String,
) {
    THREE_MONTH("3개월", 3, "3m"),
    SIX_MONTH("6개월", 6, "6m"),
    ONE_YEAR("1년", 12, "1y"),
    THREE_YEAR("3년", 36, "3y"),
    ALL("전체", null, "all");

    companion object {
        val DEFAULT = ONE_YEAR
    }
}
