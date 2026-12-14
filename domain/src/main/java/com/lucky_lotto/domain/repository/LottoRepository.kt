package com.lucky_lotto.domain.repository

import com.lucky_lotto.domain.lotto.DrawKind
import com.lucky_lotto.domain.lotto.DrawRecord
import com.lucky_lotto.domain.lotto.NumberCounts
import com.lucky_lotto.domain.lotto.Round
import com.lucky_lotto.domain.type.RangeType
import kotlinx.coroutines.flow.Flow

interface LottoRepository {
    /** 저장된 회차(회차 순서) */
    fun rounds(): Flow<List<Round>>

    /** 빠진 회차를 동행복권에서 받는다. 실패해도 알리지 않는다(0016) */
    suspend fun updateRounds(): Result<Unit>

    suspend fun round(no: Int): Round?

    /** 기간 안 번호별 횟수(고수 추첨 그래프) */
    suspend fun numberCounts(range: RangeType): NumberCounts

    /** 1회~최신 당첨 번호 6개(「1등 최다」 계산) */
    suspend fun allWinningNumbers(): List<List<Int>>

    /** 추첨 기록(최신순) */
    fun records(): Flow<List<DrawRecord>>

    suspend fun saveRecord(kind: DrawKind, label: String, games: List<List<Int>>)

    suspend fun deleteRecord(savedAt: String)
}
