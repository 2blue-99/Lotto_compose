package com.lucky_lotto.data.util

import com.lucky_lotto.data.local.entity.LottoRecodeEntity
import com.lucky_lotto.domain.lotto.DrawKind
import com.lucky_lotto.domain.lotto.DrawRecord

object Utils {
    /** 같은 저장 시각끼리 한 묶음(다섯 게임) */
    fun List<LottoRecodeEntity>.toRecords(): List<DrawRecord> =
        groupBy { it.saveDate }.map { (saved, rows) ->
            val first = rows.first()
            DrawRecord(
                savedAt = saved,
                kind = DrawKind.fromDb(first.drawType),
                label = first.drawData,
                games = rows.sortedBy { it.sequence }.map { it.numbers },
            )
        }
}
