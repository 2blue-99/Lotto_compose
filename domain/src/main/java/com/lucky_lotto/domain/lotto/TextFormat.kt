package com.lucky_lotto.domain.lotto

import java.text.NumberFormat
import java.util.Locale

object TextFormat {
    /** 2_143_812_345 → "21억 4,381만원" */
    fun money(amount: Long): String {
        val eok = amount / 100_000_000L
        val man = (amount % 100_000_000L) / 10_000L
        val comma = NumberFormat.getNumberInstance(Locale.KOREA)
        return when {
            eok > 0 && man > 0 -> "${eok}억 ${comma.format(man)}만원"
            eok > 0 -> "${eok}억원"
            man > 0 -> "${comma.format(man)}만원"
            else -> "${comma.format(amount)}원"
        }
    }

    fun twoDigits(n: Int): String = n.toString().padStart(2, '0')

    /** 복사 · 공유 글(1.2 모양 유지) */
    fun shareText(kind: DrawKind, label: String, games: List<List<Int>>, packageName: String): String {
        val head = when (kind) {
            DrawKind.LUCKY -> "[ 행운 키워드 ]\n${recordTitle(kind, label)}"
            DrawKind.GOSU -> "[ 고수 조건 ]\n${recordTitle(kind, label)}"
        }
        val rows = games.joinToString("\n") { g -> g.joinToString(" ") { twoDigits(it) } }
        return "\"행운 로또 추첨\" 결과입니다.\n\n$head\n\n[ 추첨 결과 ]\n$rows\n\n[ 무료 다운로드 ]\n\n" +
            "https://play.google.com/store/apps/details?id=$packageName"
    }
}

/** 버전 비교 — 자리별 숫자, 빈 자리는 0 (0009 · 0010) */
object AppVersion {
    private val shape = Regex("^\\d+(\\.\\d+)*$")

    fun isValid(v: String?): Boolean = !v.isNullOrBlank() && shape.matches(v.trim())

    /** current 가 target 보다 낮으면 true. target 이 비었거나 버전 모양이 아니면 false */
    fun isLower(current: String, target: String?): Boolean {
        if (!isValid(target) || !isValid(current)) return false
        val a = current.trim().split(".").map { it.toInt() }
        val b = target!!.trim().split(".").map { it.toInt() }
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x < y
        }
        return false
    }
}
