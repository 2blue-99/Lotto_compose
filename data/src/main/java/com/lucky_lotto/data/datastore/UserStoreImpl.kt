package com.lucky_lotto.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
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
    }

    override val cameraAsked: Flow<Boolean> = dataStore.data.map { it[Key.CAMERA_ASKED] ?: false }
    override val gosuCondition: Flow<String> = dataStore.data.map { it[Key.GOSU_CONDITION].orEmpty() }
    override val lastRecommendDay: Flow<String> = dataStore.data.map { it[Key.LAST_RECOMMEND_DAY].orEmpty() }

    override suspend fun setCameraAsked() { dataStore.edit { it[Key.CAMERA_ASKED] = true } }
    override suspend fun setGosuCondition(value: String) { dataStore.edit { it[Key.GOSU_CONDITION] = value } }
    override suspend fun setLastRecommendDay(day: String) { dataStore.edit { it[Key.LAST_RECOMMEND_DAY] = day } }
}
