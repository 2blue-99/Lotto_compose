package com.lucky_lotto.data.remote.datasource

import com.lucky_lotto.data.remote.model.LottoApiResponse
import com.lucky_lotto.data.remote.model.StoreApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** 동행복권 사이트 안에서 쓰는 주소(공식 API 아님 — rounds.md) */
interface LottoDataSource {
    @GET("/lt645/selectPstLt645InfoNew.do")
    suspend fun requestLottoData(
        @Query("srchDir") searchMethod: String,
        @Query("srchLtEpsd") round: String
    ): Response<LottoApiResponse>

    /** 1등 판매점(0015) */
    @GET("/wnprchsplcsrch/selectLtWnShp.do")
    suspend fun requestWinnerStores(
        @Query("srchWnShpRnk") rank: Int,
        @Query("srchLtEpsd") round: Int,
    ): Response<StoreApiResponse>
}
