package com.lucky_lotto.domain.repository

interface AnalyticsRepository {
    /** 동작 이벤트. 값은 String · Int · Long · Boolean 만 */
    fun log(event: String, params: Map<String, Any> = emptyMap())

    /** 화면 진입 — screen_view + screen_name */
    fun screen(name: String)
}
