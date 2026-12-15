package com.lucky_lotto.domain.lotto

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdRuleTest {
    private val now = 1_800_000_000_000L
    private fun resting(minutesAgo: Long) = AdRule.isResting(now - minutesAgo * 60_000L, now, AdRule.EXIT_COOLDOWN_MS)

    @Test fun `마지막 광고에서 10분이 안 됐으면 쉰다`() {
        assertTrue(resting(0))
        assertTrue(resting(9))
    }

    @Test fun `10분이 지나면 다시 보여 준다`() {
        assertFalse(resting(10))
        assertFalse(resting(60 * 24 * 7))
    }

    @Test fun `광고를 본 적이 없으면 쉬지 않는다`() = assertFalse(AdRule.isResting(0L, now, AdRule.EXIT_COOLDOWN_MS))

    @Test fun `휴대폰 날짜를 되돌려 마지막 광고가 미래이면 쉬지 않는다`() = assertFalse(resting(-60 * 24))

    @Test fun `쉬는 시간이 0분이면 쉬지 않는다`() = assertFalse(AdRule.isResting(now, now, 0L))
}
