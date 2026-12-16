package com.lucky_lotto.domain.lotto

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * 회차 날짜 계산. 휴대폰 시간대와 상관없이 한국 시간으로 계산한다(0016).
 */
object RoundCalendar {
    val KST: TimeZone = TimeZone.getTimeZone("Asia/Seoul")
    private const val WEEK_MS = 7L * 24 * 60 * 60 * 1000

    /** 1회 추첨: 2002-12-07 20:35 (한국 시간) */
    val FIRST_DRAW_MS: Long = Calendar.getInstance(KST).apply {
        clear(); set(2002, Calendar.DECEMBER, 7, 20, 35, 0)
    }.timeInMillis

    /** 지금까지 추첨이 끝난 마지막 회차 */
    fun latestRound(nowMs: Long = System.currentTimeMillis()): Int =
        if (nowMs < FIRST_DRAW_MS) 0 else ((nowMs - FIRST_DRAW_MS) / WEEK_MS).toInt() + 1

    /** n회 추첨 시각 */
    fun drawTimeOf(round: Int): Long = FIRST_DRAW_MS + (round - 1L) * WEEK_MS

    /** "2026-12-12" */
    fun isoDate(ms: Long): String = format("yyyy-MM-dd", ms)

    /** n개월 전 날짜 "yyyy-MM-dd" (한국 날짜 기준) */
    fun monthsAgo(months: Int, nowMs: Long = System.currentTimeMillis()): String {
        val c = Calendar.getInstance(KST).apply { timeInMillis = nowMs; add(Calendar.MONTH, -months) }
        return isoDate(c.timeInMillis)
    }

    /** 추천 키워드 「2027 대박」의 연도. 11월까지는 올해, 12월부터는 다음 해(0043) */
    fun wishYear(nowMs: Long = System.currentTimeMillis()): Int =
        Calendar.getInstance(KST).apply { timeInMillis = nowMs; add(Calendar.MONTH, 1) }.get(Calendar.YEAR)

    /** "2026-12-12" → "12월 12일" */
    fun monthDay(iso: String): String = parse(iso)?.let { format("M월 d일", it) } ?: iso

    /** "2026-12-12" → "2026년 12월 12일 토요일" */
    fun fullDate(iso: String): String = parse(iso)?.let { format("yyyy년 M월 d일 EEEE", it) } ?: iso

    /** "2026-12-12" → "2026년 12월 12일" */
    fun longDate(iso: String): String = parse(iso)?.let { format("yyyy년 M월 d일", it) } ?: iso

    /** "20261212" 또는 "2026-12-12" → "2026-12-12" */
    fun normalize(date: String): String =
        if (date.contains("-")) date else "${date.substring(0, 4)}-${date.substring(4, 6)}-${date.substring(6, 8)}"

    /** 기록 저장 시각(1.2 형식 유지 — 묶음 기준) */
    fun recordTime(ms: Long = System.currentTimeMillis()): String = format("yyyy. MM. dd  HH시 mm분 ss초", ms)

    /** 기록 저장 시각 → 올해는 "12.14", 올해가 아니면 "25.12.14" (0024) */
    fun recordShortDate(saved: String, nowMs: Long = System.currentTimeMillis()): String {
        val (year, month, day) = Regex("^(\\d{4})\\. (\\d{2})\\. (\\d{2})").find(saved)?.destructured ?: return saved
        return if (year == format("yyyy", nowMs)) "$month.$day" else "${year.takeLast(2)}.$month.$day"
    }

    private fun parse(iso: String): Long? = runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.KOREA).apply { timeZone = KST }.parse(iso)?.time
    }.getOrNull()

    private fun format(pattern: String, ms: Long): String =
        SimpleDateFormat(pattern, Locale.KOREA).apply { timeZone = KST }.format(ms)
}
