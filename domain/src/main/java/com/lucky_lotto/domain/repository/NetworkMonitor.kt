package com.lucky_lotto.domain.repository

import kotlinx.coroutines.flow.Flow

interface NetworkMonitor {
    /** 인터넷이 되는지. 바뀔 때마다 알려 준다 */
    val isOnline: Flow<Boolean>
}
