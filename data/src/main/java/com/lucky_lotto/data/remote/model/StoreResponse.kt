package com.lucky_lotto.data.remote.model

import com.google.gson.annotations.SerializedName
import com.lucky_lotto.domain.lotto.WinnerStore

data class StoreApiResponse(
    @SerializedName("data") val data: StoreApiData?,
)

data class StoreApiData(
    @SerializedName("list") val list: List<StoreResponse>?,
)

data class StoreResponse(
    @SerializedName("shpNm") val name: String?,
    @SerializedName("shpAddr") val address: String?,
    @SerializedName("atmtPsvYnTxt") val method: String?,
    @SerializedName("shpLat") val lat: Double?,
    @SerializedName("shpLot") val lng: Double?,
    @SerializedName("wnShpRnk") val rank: Int?,
) {
    fun toDomain() = WinnerStore(
        name = name.orEmpty().trim(),
        address = address.orEmpty().trim(),
        method = method.orEmpty().trim().ifBlank { "자동" },
        lat = lat ?: 0.0,
        lng = lng ?: 0.0,
    )
}
