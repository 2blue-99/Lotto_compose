package com.lucky_lotto.data.datastore

import kotlinx.coroutines.flow.Flow

interface UserDataStore {
    val cameraAsked: Flow<Boolean>
    val gosuCondition: Flow<String>
    val lastRecommendDay: Flow<String>
    val drawCount: Flow<Int>
    val reviewAsked: Flow<Boolean>
    val lastAdShownAt: Flow<Long>
    suspend fun setCameraAsked()
    suspend fun setGosuCondition(value: String)
    suspend fun setLastRecommendDay(day: String)
    suspend fun addDraw()
    suspend fun setReviewAsked()
    suspend fun setLastAdShownAt(millis: Long)
}
