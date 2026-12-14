package com.lucky_lotto.mvi_test.util

import android.app.Activity
import com.google.android.play.core.ktx.launchReview
import com.google.android.play.core.ktx.requestReview
import com.google.android.play.core.review.ReviewManagerFactory
import kotlinx.coroutines.CancellationException
import timber.log.Timber

/** Google Play 평가 창(0038). 띄울지는 Play가 정하고, 떴는지는 알려 주지 않는다 */
object PlayReview {
    /** 요청에 실패하면 조용히 넘어간다. [onLaunch] 는 창을 띄워 달라고 하기 직전에 부른다 */
    suspend fun ask(activity: Activity, onLaunch: suspend () -> Unit) {
        try {
            val manager = ReviewManagerFactory.create(activity)
            val info = manager.requestReview()
            onLaunch()
            manager.launchReview(activity, info)
            Timber.d("평가 창 요청을 마침")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.w("평가 창 요청 실패 $e")
        }
    }
}
