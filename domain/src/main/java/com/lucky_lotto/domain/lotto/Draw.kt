package com.lucky_lotto.domain.lotto

import com.lucky_lotto.domain.lotto.RoundCalendar.recordShortDate

enum class DrawKind {
    LUCKY, GOSU;

    /** DB 에 쓰는 값. 고수는 1.2 「통계」 값을 그대로 쓴다(0016) */
    val dbValue: String get() = if (this == LUCKY) DB_LUCKY else DB_GOSU

    /** 이벤트 값 */
    val eventValue: String get() = if (this == LUCKY) "lucky" else "gosu"

    companion object {
        const val DB_LUCKY = "행운"
        const val DB_GOSU = "통계"
        fun fromDb(value: String): DrawKind = if (value == DB_LUCKY) LUCKY else GOSU
    }
}

/** 홈 회차 카드 · 통계에 쓰는 회차 */
data class Round(
    val no: Int,
    /** "2026-12-12" */
    val date: String,
    val numbers: List<Int>,
    val bonus: Int,
    val totalSales: Long,
    val firstPrizeTotal: Long,
    val firstWinners: Int,
    val firstPrizeEach: Long,
)

/** 저장한 추첨 한 묶음(다섯 게임) */
data class DrawRecord(
    /** 저장 시각 — 묶음 기준 */
    val savedAt: String,
    val kind: DrawKind,
    /** 행운 = 키워드, 고수 = 조건 글(1.2 기록은 넣을 번호 "7, 34") */
    val label: String,
    val games: List<List<Int>>,
) {
    val title: String get() = recordTitle(kind, label)
    /** 홈 기록에 하나씩 붙일 조건 태그(0024). 행운은 키워드를 글자로 보여 주므로 비어 있다 */
    val tags: List<String> get() = if (kind == DrawKind.GOSU) title.split(GosuCondition.SEPARATOR).map(GosuCondition::shorten) else emptyList()
    /** 조건을 하나도 고르지 않은 고수 추첨 */
    val noCondition: Boolean get() = kind == DrawKind.GOSU && label.isBlank()
    val shortDate: String get() = recordShortDate(savedAt)
}

/** 기록 제목: 키워드 / 조건 / 「조건 없음」. 1.2 기록은 넣을 번호만 있어 「7, 34 넣음」으로 보여 준다(0023) */
fun recordTitle(kind: DrawKind, label: String): String = when (kind) {
    DrawKind.LUCKY -> label.ifBlank { "키워드 없음" }
    DrawKind.GOSU -> when {
        label.isBlank() -> "조건 없음"
        Regex("^\\d+(, ?\\d+)*$").matches(label.trim()) -> "${label.trim()} ${GosuCondition.NAME_INCLUDE}"
        else -> label
    }
}

/** 기간 안에 번호마다 나온 횟수 */
data class NumberCounts(
    /** 0번 칸 = 1번 공 … 44번 칸 = 45번 공 */
    val counts: List<Int>,
    val roundCount: Int,
) {
    /** 많이 나온 6개(번호 순서) */
    fun top6(): List<Int> = counts.withIndex().sortedWith(compareByDescending<IndexedValue<Int>> { it.value }.thenBy { it.index })
        .take(LottoMath.PICK).map { it.index + 1 }.sorted()

    fun countOf(number: Int): Int = counts.getOrElse(number - 1) { 0 }
}

/** 1등 판매점 한 줄(1등 1건) */
data class WinnerStore(
    val name: String,
    val address: String,
    /** 자동 · 수동 · 반자동 */
    val method: String,
    val lat: Double,
    val lng: Double,
) {
    val isInternet: Boolean get() = address.contains("dhlottery.co.kr") || (lat == 0.0 && lng == 0.0)
}

/** 같은 판매점(상호 + 주소)으로 묶은 것 */
data class StoreGroup(
    val name: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    /** 1등 방법 목록(1등 1건마다 하나) */
    val methods: List<String>,
) {
    val winCount: Int get() = methods.size
    /** "자동 2 · 수동" 처럼 보여 줄 표 */
    val methodTags: List<String> get() = methods.groupingBy { it }.eachCount().map { (k, v) -> if (v > 1) "$k $v" else k }
}

data class StoreSummary(val stores: List<StoreGroup>, val internetCount: Int) {
    val isEmpty: Boolean get() = stores.isEmpty() && internetCount == 0

    companion object {
        fun of(rows: List<WinnerStore>): StoreSummary {
            val (net, shop) = rows.partition { it.isInternet }
            val groups = shop.groupBy { it.name to it.address }.map { (k, v) ->
                StoreGroup(k.first, k.second, v.first().lat, v.first().lng, v.map { it.method })
            }.sortedByDescending { it.winCount }
            return StoreSummary(groups, net.size)
        }
    }
}
