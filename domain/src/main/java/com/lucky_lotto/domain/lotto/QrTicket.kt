package com.lucky_lotto.domain.lotto

/** 로또 용지 QR 에서 읽은 회차와 게임 */
data class QrTicket(val round: Int, val games: List<List<Int>>)

/**
 * 로또 용지 QR 글자 읽기.
 * 알려진 모양: `http://m.dhlottery.co.kr/?v=1254m031014263842q011523...` — `v=` 뒤 4자리 회차,
 * 그 뒤 게임마다 글자 1개(수동 · 자동 표시) + 두 자리 번호 6개(12자리). 끝의 숫자는 용지 번호라 쓰지 않는다.
 * ⚠️ 실제 용지로 형식을 확인해야 한다(0017 미정).
 */
object QrTicketParser {
    private val gameRegex = Regex("[A-Za-z](\\d{12})")

    fun parse(text: String): QrTicket? {
        val v = Regex("[?&]v=([^&#\\s]+)").find(text)?.groupValues?.get(1) ?: return null
        if (v.length < 4) return null
        val round = v.substring(0, 4).toIntOrNull()?.takeIf { it > 0 } ?: return null
        val games = mutableListOf<List<Int>>()
        for (m in gameRegex.findAll(v.substring(4))) {
            val digits = m.groupValues[1]
            if (digits.all { it == '0' }) continue
            val nums = digits.chunked(2).map { it.toInt() }
            if (nums.any { it !in LottoMath.MIN..LottoMath.MAX } || nums.toSet().size != LottoMath.PICK) return null
            games += nums.sorted()
        }
        if (games.isEmpty() || games.size > LottoMath.GAMES) return null
        return QrTicket(round, games)
    }
}
