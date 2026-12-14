package com.lucky_lotto.domain.lotto

/** 평가 창을 요청할 때인지 정한다(0038) */
object ReviewRule {
    const val DRAWS = 10

    fun isDue(drawCount: Int, asked: Boolean): Boolean = !asked && drawCount >= DRAWS
}
