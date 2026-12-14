package com.lucky_lotto.data.repo

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.repository.AnalyticsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsRepositoryImpl @Inject constructor(
    private val analytics: FirebaseAnalytics,
) : AnalyticsRepository {
    override fun log(event: String, params: Map<String, Any>) {
        val bundle = Bundle()
        params.forEach { (k, v) ->
            when (v) {
                is String -> bundle.putString(k, v)
                is Int -> bundle.putLong(k, v.toLong())
                is Long -> bundle.putLong(k, v)
                is Boolean -> bundle.putString(k, v.toString())
                else -> bundle.putString(k, v.toString())
            }
        }
        analytics.logEvent(event, bundle)
    }

    override fun screen(name: String) {
        analytics.logEvent(AnalyticsEvent.SCREEN_VIEW, Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, name)
        })
    }
}
