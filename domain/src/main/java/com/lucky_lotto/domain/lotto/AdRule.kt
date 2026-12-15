package com.lucky_lotto.domain.lotto

/** 앱 오픈 광고를 쉬는 시간인지 정한다(0042) */
object AdRule {
    /** 종료 광고는 Remote Config와 상관없이 10분으로 고정한다 */
    const val EXIT_COOLDOWN_MS = 10 * 60 * 1000L

    /** 마지막 광고 시각이 지금보다 뒤이면(휴대폰 날짜를 바꾼 경우) 쉬는 시간이 끝난 것으로 본다 */
    fun isResting(lastShownAt: Long, now: Long, cooldownMs: Long): Boolean = now - lastShownAt in 0 until cooldownMs
}
