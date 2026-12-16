package com.lucky_lotto.domain.lotto

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class RoundCalendarTest {
    private fun kst(y: Int, m: Int, d: Int, h: Int = 12) =
        Calendar.getInstance(RoundCalendar.KST).apply { clear(); set(y, m - 1, d, h, 0, 0) }.timeInMillis

    @Test
    fun `추천 키워드의 연도는 12월부터 다음 해다`() {
        assertEquals(2026, RoundCalendar.wishYear(kst(2026, 11, 30, 23)))
        assertEquals(2027, RoundCalendar.wishYear(kst(2026, 12, 1, 0)))
        assertEquals(2027, RoundCalendar.wishYear(kst(2026, 12, 31, 23)))
        assertEquals(2027, RoundCalendar.wishYear(kst(2027, 1, 1, 0)))
        assertEquals(2027, RoundCalendar.wishYear(kst(2027, 1, 31)))
    }
}
