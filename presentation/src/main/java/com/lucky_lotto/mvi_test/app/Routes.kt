package com.lucky_lotto.mvi_test.app

import com.lucky_lotto.domain.analytics.AnalyticsEvent.Screen

object Routes {
    const val HOME = "home"
    const val LUCKY = "lucky"
    const val GOSU = "gosu"
    const val MAP = "map"
    const val QR = "qr"
    const val SETTINGS = "settings"
    const val LICENSES = "licenses"

    /** screen_view 이름(0018). 라이선스 화면은 목록에 없어 보내지 않는다 */
    fun screenName(route: String?): String? = when (route) {
        HOME -> Screen.HOME
        LUCKY -> Screen.LUCKY_DRAW
        GOSU -> Screen.GOSU_DRAW
        MAP -> Screen.WINNER_MAP
        QR -> Screen.QR_SCAN
        SETTINGS -> Screen.SETTINGS
        else -> null
    }
}
