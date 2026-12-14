package com.lucky_lotto.domain.lotto

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewRuleTest {
    @Test fun `10번을 채우기 전에는 요청하지 않는다`() = assertFalse(ReviewRule.isDue(9, asked = false))

    @Test fun `10번부터 요청한다`() {
        assertTrue(ReviewRule.isDue(10, asked = false))
        assertTrue(ReviewRule.isDue(13, asked = false))
    }

    @Test fun `한 번 요청했으면 다시 하지 않는다`() = assertFalse(ReviewRule.isDue(20, asked = true))
}
