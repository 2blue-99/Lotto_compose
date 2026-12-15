package com.lucky_lotto.domain.repository

import com.lucky_lotto.domain.lotto.GosuCondition
import com.lucky_lotto.domain.model.Keyword
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    /** 최근 키워드(최신순) */
    fun keywords(): Flow<List<Keyword>>
    suspend fun addKeyword(title: String)
    suspend fun deleteKeyword(id: Int)

    /** 고수 추첨 조건 기억(0016) */
    val gosuCondition: Flow<GosuCondition>
    suspend fun saveGosuCondition(condition: GosuCondition)

    /** 카메라 권한을 한 번이라도 물었는지 */
    val cameraAsked: Flow<Boolean>
    suspend fun setCameraAsked()

    /** 권장 업데이트 팝업을 마지막으로 띄운 날 "yyyy-MM-dd" */
    suspend fun lastRecommendDay(): String
    suspend fun setLastRecommendDay(day: String)

    /** 끝까지 나온 추첨 횟수를 1 더한다(0038) */
    suspend fun addDraw()
    /** 평가 창을 요청할 때인지 */
    suspend fun isReviewDue(): Boolean
    suspend fun setReviewAsked()

    /** 앱 오픈 광고(추첨 · 종료)를 마지막으로 보여 준 시각. 없으면 0(0042) */
    suspend fun lastAdShownAt(): Long
    suspend fun setLastAdShownAt(millis: Long)
}
