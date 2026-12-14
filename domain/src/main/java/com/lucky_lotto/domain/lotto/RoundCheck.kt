package com.lucky_lotto.domain.lotto

/**
 * 동행복권이 준 회차 값 검사(0037). 통과해야 저장하고, 저장된 회차도 통과하지 못하면 다시 받는다.
 */
enum class RoundCheck {
    Ok,
    /** 아직 번호가 없거나 집계가 끝나지 않음 */
    NotReady,
    /** 번호나 날짜가 이상함 */
    Bad;

    companion object {
        private val DATE = Regex("^\\d{4}(-\\d{2}-\\d{2}|\\d{4})$")

        fun of(date: String?, numbers: List<Int>, bonus: Int, firstWinners: Int, totalSales: Long): RoundCheck = when {
            numbers.all { it == 0 } && bonus == 0 -> NotReady
            !validNumbers(numbers, bonus) || date == null || !DATE.matches(date) -> Bad
            // 1등이 없던 회차도 총 판매 금액은 늘 있었다(1~1254회)
            firstWinners == 0 && totalSales == 0L -> NotReady
            else -> Ok
        }

        /** 번호 6개와 보너스가 1~45 이고 서로 다르다 */
        fun validNumbers(numbers: List<Int>, bonus: Int): Boolean {
            val all = numbers + bonus
            return all.size == LottoMath.PICK + 1 && all.all { it in 1..LottoMath.MAX } && all.toSet().size == all.size
        }
    }
}
