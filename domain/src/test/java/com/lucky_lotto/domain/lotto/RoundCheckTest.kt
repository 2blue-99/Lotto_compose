package com.lucky_lotto.domain.lotto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class RoundCheckTest {
    private val nums = listOf(1, 2, 3, 4, 5, 6)
    private fun check(date: String? = "20261219", n: List<Int> = nums, bonus: Int = 7, winners: Int = 10, sales: Long = 100) =
        RoundCheck.of(date, n, bonus, winners, sales)

    @Test fun `온전한 회차`() {
        assertEquals(RoundCheck.Ok, check())
        assertEquals(RoundCheck.Ok, check(date = "2026-12-19"))
    }

    @Test fun `1등이 없어도 판매 금액이 있으면 온전하다 - 463회`() = assertEquals(RoundCheck.Ok, check(winners = 0, sales = 24_602_575_500))

    @Test fun `번호가 모두 비었거나 집계 전이면 아직`() {
        assertEquals(RoundCheck.NotReady, check(n = List(6) { 0 }, bonus = 0))
        assertEquals(RoundCheck.NotReady, check(winners = 0, sales = 0))
    }

    @Test fun `번호나 날짜가 이상하면 Bad`() {
        assertEquals(RoundCheck.Bad, check(n = listOf(0, 2, 3, 4, 5, 6)))
        assertEquals(RoundCheck.Bad, check(n = listOf(1, 2, 3, 4, 5, 46)))
        assertEquals(RoundCheck.Bad, check(n = listOf(1, 1, 3, 4, 5, 6)))
        assertEquals(RoundCheck.Bad, check(bonus = 6))
        assertEquals(RoundCheck.Bad, check(date = null))
        assertEquals(RoundCheck.Bad, check(date = "12월 19일"))
        assertFalse(RoundCheck.validNumbers(listOf(1, 2, 3), 4))
    }
}
