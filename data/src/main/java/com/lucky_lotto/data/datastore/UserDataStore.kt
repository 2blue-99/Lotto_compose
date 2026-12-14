package com.lucky_lotto.data.datastore

import kotlinx.coroutines.flow.Flow

interface UserDataStore {
    val cameraAsked: Flow<Boolean>
    val gosuCondition: Flow<String>
    val lastRecommendDay: Flow<String>
    suspend fun setCameraAsked()
    suspend fun setGosuCondition(value: String)
    suspend fun setLastRecommendDay(day: String)
}
