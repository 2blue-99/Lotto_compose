package com.lucky_lotto.domain.lotto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LottoMathTest {
    @Test fun `홀짝은 2로 나눈 나머지로 센다 - 1_2 의 3의 배수 오류`() {
        val s = LottoMath.stats(listOf(1, 2, 3, 4, 5, 6))
        assertEquals(3, s.odd)
        assertEquals("3:3", s.oddEvenText)
    }

    @Test fun `문서 예시 3 11 19 24 32 40`() {
        val s = LottoMath.stats(listOf(3, 11, 19, 24, 32, 40))
        assertEquals(129, s.sum)
        assertEquals("3:3", s.oddEvenText)
        assertEquals("3:3", s.highLowText) // 24 32 40 고, 3 11 19 저
        assertEquals(2, s.ac)
        assertEquals(0, s.consecutive)
    }

    @Test fun `고저는 23 이상이 고`() {
        assertEquals("1:5", LottoMath.stats(listOf(1, 2, 3, 4, 22, 23)).highLowText)
    }

    @Test fun `연속 번호 쌍`() {
        assertEquals(3, LottoMath.consecutive(listOf(1, 2, 3, 10, 11, 40)))
    }

    @Test fun `등수`() {
        val win = listOf(3, 14, 26, 31, 38, 42); val bonus = 17
        assertEquals(1, LottoMath.rank(win, win, bonus))
        assertEquals(2, LottoMath.rank(listOf(3, 14, 26, 31, 38, 17), win, bonus))
        assertEquals(3, LottoMath.rank(listOf(3, 14, 26, 31, 38, 1), win, bonus))
        assertEquals(4, LottoMath.rank(listOf(3, 14, 26, 31, 2, 1), win, bonus))
        assertEquals(5, LottoMath.rank(listOf(3, 14, 26, 4, 2, 1), win, bonus))
        assertEquals(0, LottoMath.rank(listOf(3, 14, 5, 4, 2, 1), win, bonus))
    }
}

class GeneratorTest {
    @Test fun `행운 추첨은 다섯 게임 모두 서로 다른 번호 6개`() {
        repeat(200) {
            val games = NumberGenerator.lucky("부자 되자")
            assertEquals(5, games.size)
            games.forEach { g ->
                assertEquals(6, g.toSet().size)
                assertTrue(g.all { it in 1..45 })
                assertEquals(g.sorted(), g)
            }
        }
    }

    @Test fun `넣을 번호가 있어도 한 게임 안에 중복이 없다 - 1_2 오류`() {
        val c = GosuCondition(include = setOf(7, 34))
        repeat(300) {
            val r = NumberGenerator.gosu(c, Random(it)) as GosuDrawResult.Success
            r.games.forEach { g -> assertEquals(6, g.toSet().size); assertTrue(g.containsAll(listOf(7, 34))) }
        }
    }

    @Test fun `조건을 모두 지킨다`() {
        val c = GosuCondition(include = setOf(7), exclude = setOf(1, 45), oddCount = 3, highCount = 3,
            sumRange = SumRange.R101_140, acLevel = AcLevel.MID, consecutiveMax = 0)
        val r = NumberGenerator.gosu(c, Random(1)) as GosuDrawResult.Success
        r.games.forEach { g -> assertTrue(c.matches(g)) }
    }

    @Test fun `불가능한 조합은 뽑기 전에 알린다`() {
        assertEquals(GosuDrawResult.Impossible, NumberGenerator.gosu(GosuCondition(include = setOf(2, 4, 6, 8, 10, 12), oddCount = 3)))
        assertEquals(GosuDrawResult.Impossible, NumberGenerator.gosu(GosuCondition(exclude = (1..40).toSet())))
        assertEquals(GosuDrawResult.Impossible, NumberGenerator.gosu(GosuCondition(include = setOf(40, 41, 42, 43), sumRange = SumRange.UPTO_100)))
        assertEquals(GosuDrawResult.Impossible, NumberGenerator.gosu(GosuCondition(include = setOf(1, 2, 3), consecutiveMax = 1)))
    }

    @Test fun `10000번 안에 못 찾으면 NotFound`() {
        // 많이 퍼짐이면서 연속 2쌍 이상 고정 — 매우 드문 조합을 적은 시도로
        val c = GosuCondition(acLevel = AcLevel.HIGH, sumRange = SumRange.FROM_181)
        assertEquals(GosuDrawResult.NotFound, NumberGenerator.gosu(c, Random(3), maxTry = 1))
    }

    @Test fun `10000번 시도 속도`() {
        val c = GosuCondition(oddCount = 5, highCount = 1, sumRange = SumRange.UPTO_100, acLevel = AcLevel.HIGH, consecutiveMax = 0)
        val t = System.currentTimeMillis()
        NumberGenerator.gosu(c, Random(5))
        val ms = System.currentTimeMillis() - t
        println("고수 추첨 어려운 조건 걸린 시간: ${ms}ms")
        assertTrue(ms < 3000)
    }
}

class ConditionTest {
    @Test fun `저장 글로 바꿨다가 되돌린다`() {
        val c = GosuCondition(setOf(7, 34), setOf(1), 3, 2, SumRange.R141_180, AcLevel.MID, 1)
        assertEquals(c, GosuCondition.decode(c.encode()))
        assertEquals(GosuCondition(), GosuCondition.decode(""))
        assertEquals(GosuCondition(), GosuCondition.decode("깨진 값"))
    }

    @Test fun `칩 글과 줄임`() {
        val c = GosuCondition(include = setOf(34, 7), oddCount = 3, sumRange = SumRange.R101_140)
        assertEquals("7, 34 넣음 · 홀:짝 3:3 · 총합 101~140", c.summary())
        assertEquals("7 외 4개", GosuCondition.shortNumbers(setOf(7, 9, 12, 20, 30)))
    }
}

class QrTest {
    @Test fun `QR 글자 읽기`() {
        val t = QrTicketParser.parse("http://m.dhlottery.co.kr/?v=1254m031426313842q011523334445n0000000000001234567890")!!
        assertEquals(1254, t.round)
        assertEquals(listOf(listOf(3, 14, 26, 31, 38, 42), listOf(1, 15, 23, 33, 44, 45)), t.games)
    }

    @Test fun `로또 용지가 아닌 QR`() {
        assertNull(QrTicketParser.parse("https://example.com"))
        assertNull(QrTicketParser.parse("hello"))
        assertNull(QrTicketParser.parse("http://m.dhlottery.co.kr/?v=1254m991426313842"))
    }
}

class CalendarTest {
    private fun kst(y: Int, m: Int, d: Int, h: Int, min: Int) = java.util.Calendar.getInstance(RoundCalendar.KST).apply { clear(); set(y, m - 1, d, h, min) }.timeInMillis

    @Test fun `최신 회차 - 토요일 20시 35분 기준`() {
        assertEquals(1, RoundCalendar.latestRound(kst(2002, 12, 7, 20, 35)))
        assertEquals(0, RoundCalendar.latestRound(kst(2002, 12, 7, 20, 34)))
        // 1254회 = 2026-12-12 토요일
        assertEquals("2026-12-12", RoundCalendar.isoDate(RoundCalendar.drawTimeOf(1254)))
        assertEquals(1253, RoundCalendar.latestRound(kst(2026, 12, 12, 20, 0)))
        assertEquals(1254, RoundCalendar.latestRound(kst(2026, 12, 12, 21, 0)))
    }

    @Test fun `요일은 날짜로 계산`() {
        assertEquals("2026년 12월 12일 토요일", RoundCalendar.fullDate("2026-12-12"))
    }

    @Test fun `기록 날짜 - 올해가 아니면 연도를 붙인다`() {
        val saved = "2026. 12. 31  23시 59분 59초"
        assertEquals("12.31", RoundCalendar.recordShortDate(saved, kst(2026, 12, 31, 23, 59)))
        assertEquals("26.12.31", RoundCalendar.recordShortDate(saved, kst(2027, 1, 1, 0, 0)))
        assertEquals("25.12.14", RoundCalendar.recordShortDate("2025. 12. 14  15시 38분 48초", kst(2026, 12, 14, 9, 0)))
    }
}

class TextTest {
    @Test fun `버전 비교 - 1_2 오류`() {
        assertFalse(AppVersion.isLower("2.0", "1.5"))
        assertFalse(AppVersion.isLower("2.0.0", "1.9.9"))
        assertTrue(AppVersion.isLower("1.2", "1.2.1"))
        assertFalse(AppVersion.isLower("1.2", "1.2.0"))
        assertFalse(AppVersion.isLower("2.0.0", ""))
        assertFalse(AppVersion.isLower("2.0.0", "abc"))
    }

    @Test fun `금액`() {
        assertEquals("21억 4,381만원", TextFormat.money(2_143_812_345))
        assertEquals("21억원", TextFormat.money(2_100_000_000))
    }

    @Test fun `기록 제목`() {
        assertEquals("7, 34 넣음", recordTitle(DrawKind.GOSU, "7, 34"))
        assertEquals("조건 없음", recordTitle(DrawKind.GOSU, ""))
        assertEquals("홀:짝 3:3", recordTitle(DrawKind.GOSU, "홀:짝 3:3"))
        assertEquals("부자 되자", recordTitle(DrawKind.LUCKY, "부자 되자"))
    }

    @Test fun `기록 태그`() {
        fun rec(kind: DrawKind, label: String) = DrawRecord("2026. 12. 14  15시 38분 48초", kind, label, emptyList())
        val all = GosuCondition(setOf(7, 34), setOf(1, 45), 3, 3, SumRange.R101_140, AcLevel.MID, 1)
        assertEquals(
            listOf("7, 34 넣음", "1, 45 뺌", "홀:짝 3:3", "고:저 3:3", "101~140", "적당히 퍼짐", "1쌍까지"),
            rec(DrawKind.GOSU, all.summary()).tags,
        )
        assertEquals(listOf("7, 34 넣음"), rec(DrawKind.GOSU, "7, 34").tags)
        assertEquals(listOf("조건 없음"), rec(DrawKind.GOSU, "").tags)
        assertEquals(listOf("연속 없음"), rec(DrawKind.GOSU, GosuCondition(consecutiveMax = 0).summary()).tags)
        assertEquals(listOf("1, 45 뺌", "홀:짝 3:3", "고:저 3:3", "101~140", "적당히 퍼짐", "1쌍까지"), all.chips().drop(1).map { it.shortText })
        assertTrue(rec(DrawKind.GOSU, "").noCondition)
        assertTrue(rec(DrawKind.LUCKY, "돈 · 복").tags.isEmpty())
    }

    @Test fun `1등 최다`() {
        val t = TopPick.of(listOf(listOf(1, 3, 5, 24, 30, 40), listOf(1, 3, 5, 24, 30, 42), listOf(2, 4, 6, 8, 10, 11)))
        assertEquals(3, t.oddCount)
        assertEquals(3, t.highCount)
    }
}
