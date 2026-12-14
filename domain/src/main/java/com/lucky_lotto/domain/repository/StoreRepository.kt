package com.lucky_lotto.domain.repository

import com.lucky_lotto.domain.lotto.WinnerStore

interface StoreRepository {
    /** 1등 판매점 — 저장하지 않고 열 때마다 받는다(0016) */
    suspend fun winnerStores(round: Int): Result<List<WinnerStore>>
}
