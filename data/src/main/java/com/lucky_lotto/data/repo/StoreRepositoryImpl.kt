package com.lucky_lotto.data.repo

import com.lucky_lotto.data.remote.datasource.LottoDataSource
import com.lucky_lotto.domain.lotto.WinnerStore
import com.lucky_lotto.domain.repository.StoreRepository
import timber.log.Timber
import javax.inject.Inject

class StoreRepositoryImpl @Inject constructor(
    private val api: LottoDataSource,
) : StoreRepository {
    override suspend fun winnerStores(round: Int): Result<List<WinnerStore>> = runCatching {
        val res = api.requestWinnerStores(rank = 1, round = round)
        if (!res.isSuccessful) error("판매점 받기 실패 ${res.code()}")
        (res.body()?.data?.list ?: error("판매점 목록이 없는 응답")).filter { (it.rank ?: 1) == 1 }.map { it.toDomain() }
    }.onFailure { Timber.e(it) }
}
