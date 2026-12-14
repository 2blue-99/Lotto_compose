package com.lucky_lotto.domain.lotto

/** 고수 추첨 총합 구간 4칸 */
enum class SumRange(val label: String, val range: IntRange) {
    UPTO_100("~100", 21..100),
    R101_140("101~140", 101..140),
    R141_180("141~180", 141..180),
    FROM_181("181~", 181..255);

    companion object {
        fun of(sum: Int): SumRange = entries.first { sum in it.range }
    }
}

/**
 * 번호 분포 3칸. AC값(여섯 번호끼리의 차이가 몇 가지인지 - 5) 구간으로 나눈다.
 * 역대 1등 1~1254회: 0~6 = 15%, 7~8 = 49%, 9~10 = 36%.
 */
enum class AcLevel(val label: String, val range: IntRange) {
    LOW("조금 퍼짐", 0..6),
    MID("적당히 퍼짐", 7..8),
    HIGH("많이 퍼짐", 9..10),
}

/**
 * 고수 추첨 조건. 홀짝 · 고저 · 총합은 하나만 고른다(0016).
 * 값이 null 이면 그 조건을 쓰지 않는다.
 */
data class GosuCondition(
    val include: Set<Int> = emptySet(),
    val exclude: Set<Int> = emptySet(),
    /** 홀수 개수(1~5). 예 3 = 홀짝 3:3 */
    val oddCount: Int? = null,
    /** 23 이상 개수(1~5). 예 2 = 고저 2:4 */
    val highCount: Int? = null,
    val sumRange: SumRange? = null,
    /** 번호 분포(AC값 구간) */
    val acLevel: AcLevel? = null,
    /** 연속 번호 최대 쌍(0 · 1 · 2) */
    val consecutiveMax: Int? = null,
) {
    val isEmpty: Boolean
        get() = include.isEmpty() && exclude.isEmpty() && oddCount == null && highCount == null &&
            sumRange == null && acLevel == null && consecutiveMax == null

    fun matches(numbers: List<Int>): Boolean {
        if (!numbers.containsAll(include)) return false
        if (numbers.any { it in exclude }) return false
        val s = LottoMath.stats(numbers)
        if (oddCount != null && s.odd != oddCount) return false
        if (highCount != null && s.high != highCount) return false
        if (sumRange != null && s.sum !in sumRange.range) return false
        if (acLevel != null && s.ac !in acLevel.range) return false
        if (consecutiveMax != null && s.consecutive > consecutiveMax) return false
        return true
    }

    /** 이벤트에 보낼 조건 종류(값은 보내지 않음, 0011) */
    fun kinds(): List<String> = buildList {
        if (include.isNotEmpty()) add(KIND_INCLUDE)
        if (exclude.isNotEmpty()) add(KIND_EXCLUDE)
        if (oddCount != null) add(KIND_ODD_EVEN)
        if (highCount != null) add(KIND_HIGH_LOW)
        if (sumRange != null) add(KIND_SUM_RANGE)
        if (acLevel != null) add(KIND_AC_MIN)
        if (consecutiveMax != null) add(KIND_CONSECUTIVE)
    }

    /** 기록 · 공유에 쓰는 글. 예 "7, 34 넣음 · 홀:짝 3:3" (조건이 없으면 빈 글) */
    fun summary(): String = chips().joinToString(SEPARATOR) { it.text }

    /** 아래 판에 보이는 칩 목록 */
    fun chips(): List<ConditionChip> = buildList {
        if (include.isNotEmpty()) add(ConditionChip(KIND_INCLUDE, NAME_INCLUDE, shortNumbers(include), nameLast = true))
        if (exclude.isNotEmpty()) add(ConditionChip(KIND_EXCLUDE, NAME_EXCLUDE, shortNumbers(exclude), nameLast = true))
        oddCount?.let { add(ConditionChip(KIND_ODD_EVEN, NAME_ODD_EVEN, "$it:${LottoMath.PICK - it}")) }
        highCount?.let { add(ConditionChip(KIND_HIGH_LOW, NAME_HIGH_LOW, "$it:${LottoMath.PICK - it}")) }
        sumRange?.let { add(ConditionChip(KIND_SUM_RANGE, NAME_SUM, it.label)) }
        acLevel?.let { add(ConditionChip(KIND_AC_MIN, NAME_SPREAD, it.label)) }
        consecutiveMax?.let { add(ConditionChip(KIND_CONSECUTIVE, NAME_CONSECUTIVE, consecutiveLabel(it))) }
    }

    fun without(kind: String): GosuCondition = when (kind) {
        KIND_INCLUDE -> copy(include = emptySet())
        KIND_EXCLUDE -> copy(exclude = emptySet())
        KIND_ODD_EVEN -> copy(oddCount = null)
        KIND_HIGH_LOW -> copy(highCount = null)
        KIND_SUM_RANGE -> copy(sumRange = null)
        KIND_AC_MIN -> copy(acLevel = null)
        KIND_CONSECUTIVE -> copy(consecutiveMax = null)
        else -> this
    }

    /** 휴대폰에 저장할 글 */
    fun encode(): String = listOf(
        include.sorted().joinToString(","),
        exclude.sorted().joinToString(","),
        oddCount?.toString().orEmpty(),
        highCount?.toString().orEmpty(),
        sumRange?.name.orEmpty(),
        acLevel?.name.orEmpty(),
        consecutiveMax?.toString().orEmpty(),
    ).joinToString("|")

    companion object {
        const val KIND_INCLUDE = "include"
        const val KIND_EXCLUDE = "exclude"
        const val KIND_ODD_EVEN = "odd_even"
        const val KIND_HIGH_LOW = "high_low"
        const val KIND_SUM_RANGE = "sum_range"
        const val KIND_AC_MIN = "ac_min"
        const val KIND_CONSECUTIVE = "consecutive"

        /** 저장한 조건 글에서 조건 사이에 넣는 글자. 기록 태그는 여기서 나눈다(0024) */
        const val SEPARATOR = " · "

        // 화면에 보이는 조건 이름. 상자 제목 · 칩 · 결과 한 줄 · 기록 · 공유 글이 모두 이 이름을 쓴다(0023)
        const val NAME_INCLUDE = "넣음"
        const val NAME_EXCLUDE = "뺌"
        const val NAME_ODD_EVEN = "홀:짝"
        const val NAME_HIGH_LOW = "고:저"
        const val NAME_SUM = "총합"
        const val NAME_SPREAD = "번호 분포"
        const val NAME_CONSECUTIVE = "연속 번호"

        /** 칩에 보이는 선택지 */
        val ODD_OPTIONS = listOf(1, 2, 3, 4, 5)
        val HIGH_OPTIONS = listOf(1, 2, 3, 4, 5)
        val CONSECUTIVE_OPTIONS = listOf(0, 1, 2)

        /**
         * 칩 · 태그에는 값만 보여 준다(0025). 예 「연속 번호 2쌍까지」 → 「2쌍까지」, 「총합 101~140」 → 「101~140」.
         * 값만으로는 구분되지 않는 것은 이름을 남긴다: 홀:짝 · 고:저(둘 다 3:3일 수 있음), 「연속 없음」.
         */
        fun shorten(text: String): String = when (text) {
            "$NAME_CONSECUTIVE ${consecutiveLabel(0)}" -> "연속 ${consecutiveLabel(0)}"
            else -> text.removePrefix("$NAME_SUM ").removePrefix("$NAME_SPREAD ").removePrefix("$NAME_CONSECUTIVE ")
        }

        fun consecutiveLabel(max: Int): String = if (max == 0) "없음" else "${max}쌍까지"

        /** 넣을 · 뺄 번호가 5개 이상이면 「7 외 4개」 */
        fun shortNumbers(numbers: Set<Int>): String {
            val sorted = numbers.sorted()
            return if (sorted.size >= 5) "${sorted.first()} 외 ${sorted.size - 1}개" else sorted.joinToString(", ")
        }

        fun decode(text: String?): GosuCondition {
            if (text.isNullOrBlank()) return GosuCondition()
            return runCatching {
                val p = text.split("|")
                fun nums(s: String) = s.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..45 }.toSet()
                GosuCondition(
                    include = nums(p[0]),
                    exclude = nums(p[1]) - nums(p[0]),
                    oddCount = p[2].toIntOrNull()?.takeIf { it in ODD_OPTIONS },
                    highCount = p[3].toIntOrNull()?.takeIf { it in HIGH_OPTIONS },
                    sumRange = SumRange.entries.firstOrNull { it.name == p[4] },
                    acLevel = AcLevel.entries.firstOrNull { it.name == p[5] },
                    consecutiveMax = p[6].toIntOrNull()?.takeIf { it in CONSECUTIVE_OPTIONS },
                )
            }.getOrDefault(GosuCondition())
        }
    }
}

/** 고른 조건 하나. [nameLast] 면 「13, 16 넣음」처럼 값 뒤에 이름이 온다 */
data class ConditionChip(val kind: String, val name: String, val value: String, val nameLast: Boolean = false) {
    val text: String get() = if (nameLast) "$value $name" else "$name $value"
    /** 칩 · 태그에 보이는 짧은 글 */
    val shortText: String get() = GosuCondition.shorten(text)
}
