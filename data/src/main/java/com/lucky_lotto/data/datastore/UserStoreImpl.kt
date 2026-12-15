package com.lucky_lotto.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserStoreImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : UserDataStore {
    object Key {
        /** 1.2와 같은 키 — 카메라 권한을 한 번 물었는지 */
        val CAMERA_ASKED = booleanPreferencesKey("require_camera_permission")
        val GOSU_CONDITION = stringPreferencesKey("gosu_condition")
        val LAST_RECOMMEND_DAY = stringPreferencesKey("last_recommend_update_day")
        val DRAW_COUNT = intPreferencesKey("draw_count")
        val REVIEW_ASKED = booleanPreferencesKey("review_asked")
        val LAST_AD_SHOWN_AT = longPreferencesKey("last_ad_shown_at")
    }

    override val cameraAsked: Flow<Boolean> = dataStore.data.map { it[Key.CAMERA_ASKED] ?: false }
    override val gosuCondition: Flow<String> = dataStore.data.map { it[Key.GOSU_CONDITION].orEmpty() }
    override val lastRecommendDay: Flow<String> = dataStore.data.map { it[Key.LAST_RECOMMEND_DAY].orEmpty() }
    override val drawCount: Flow<Int> = dataStore.data.map { it[Key.DRAW_COUNT] ?: 0 }
    override val reviewAsked: Flow<Boolean> = dataStore.data.map { it[Key.REVIEW_ASKED] ?: false }
    override val lastAdShownAt: Flow<Long> = dataStore.data.map { it[Key.LAST_AD_SHOWN_AT] ?: 0L }

    override suspend fun setCameraAsked() { dataStore.edit { it[Key.CAMERA_ASKED] = true } }
    override suspend fun setGosuCondition(value: String) { dataStore.edit { it[Key.GOSU_CONDITION] = value } }
    override suspend fun setLastRecommendDay(day: String) { dataStore.edit { it[Key.LAST_RECOMMEND_DAY] = day } }
    override suspend fun addDraw() { dataStore.edit { it[Key.DRAW_COUNT] = (it[Key.DRAW_COUNT] ?: 0) + 1 } }
    override suspend fun setReviewAsked() { dataStore.edit { it[Key.REVIEW_ASKED] = true } }
    override suspend fun setLastAdShownAt(millis: Long) { dataStore.edit { it[Key.LAST_AD_SHOWN_AT] = millis } }
}
