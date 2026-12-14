package com.lucky_lotto.domain.model

data class RemoteConfig(
    val adShowProbability: Int = 30,        // 광고 노출 확률 (%)
    val adCooldownMinutes: Int = 10,        // 광고 노출 후 쿨다운 (분)
    val forcedUpdate: Boolean = false,      // 앱 버전 < forced_update_version
    val recommendUpdate: Boolean = false,   // 앱 버전 < recommend_update_version
    val fetchNote: String = "",             // 강제 업데이트 안내 문구
)
