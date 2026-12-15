package com.lucky_lotto.mvi_test.ads

import android.app.Activity
import androidx.compose.runtime.staticCompositionLocalOf
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.lucky_lotto.domain.analytics.AnalyticsEvent
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Param
import com.lucky_lotto.domain.analytics.AnalyticsEvent.Value
import com.lucky_lotto.domain.lotto.AdRule
import com.lucky_lotto.domain.repository.AnalyticsRepository
import com.lucky_lotto.domain.repository.UserRepository
import com.lucky_lotto.mvi_test.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.random.Random

/**
 * 광고 두 가지(ads-billing.md).
 * - 앱 오픈 광고: 추첨 시작(10분 · 30% 규칙) · 종료(10분 규칙만, 0042). 불러온 광고는 4시간 쓴다.
 * - 전면 광고: QR 결과 전 늘 보여 준다.
 * 이벤트 ad_show 는 실제로 화면에 보였을 때만 남긴다(0018).
 */
class AdController(
    private val activity: Activity,
    private val analytics: AnalyticsRepository,
    private val user: UserRepository,
    private val scope: CoroutineScope,
) {
    private var openAd: AppOpenAd? = null
    private var openLoadedAt = 0L
    private var openLoading = false
    private var lastShownAt = 0L
    private var showing = false

    private var interstitial: InterstitialAd? = null
    private var interstitialLoading = false

    private var probability = 30
    private var cooldownMs = 10 * 60 * 1000L

    init {
        runCatching { MobileAds.initialize(activity) }
        loadOpenAd()
        loadInterstitial()
        // 앱을 껐다 켜도 쉬는 시간이 이어지게 한다(0042)
        scope.launch {
            val saved = user.lastAdShownAt()
            if (lastShownAt == 0L) lastShownAt = saved
        }
    }

    fun updateConfig(probabilityPercent: Int, cooldownMinutes: Int) {
        probability = probabilityPercent.coerceIn(0, 100)
        cooldownMs = cooldownMinutes.coerceAtLeast(0) * 60 * 1000L
    }

    /** 추첨 시작 때. 광고를 안 보여 주거나 끝나면 [onDone] */
    fun showDrawAd(place: String, onDone: () -> Unit) {
        if (isResting(cooldownMs) || Random.nextInt(100) >= probability) {
            onDone(); return
        }
        showOpenAd(place, onDone)
    }

    /** 종료 팝업 [네]. 마지막 광고에서 10분이 지났고 준비된 광고가 있으면 보여 준다(0042) */
    fun showExitAd(onDone: () -> Unit) {
        if (isResting(AdRule.EXIT_COOLDOWN_MS)) {
            onDone(); return
        }
        showOpenAd(PLACE_EXIT, onDone)
    }

    private fun isResting(cooldown: Long) = AdRule.isResting(lastShownAt, System.currentTimeMillis(), cooldown)

    /** QR 결과 전. 광고가 없으면 [onFail] 뒤 결과로 */
    fun showQrAd(onDone: () -> Unit, onFail: () -> Unit) {
        val ad = interstitial
        if (ad == null || showing) {
            log(AnalyticsEvent.AD_FAIL, Value.INTERSTITIAL, PLACE_QR)
            loadInterstitial()
            onFail(); onDone(); return
        }
        showing = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                log(AnalyticsEvent.AD_SHOW, Value.INTERSTITIAL, PLACE_QR)
            }

            override fun onAdDismissedFullScreenContent() {
                interstitial = null; showing = false; loadInterstitial(); onDone()
            }

            override fun onAdFailedToShowFullScreenContent(e: AdError) {
                Timber.e("전면 광고 보여 주기 실패 $e")
                log(AnalyticsEvent.AD_FAIL, Value.INTERSTITIAL, PLACE_QR)
                interstitial = null; showing = false; loadInterstitial(); onFail(); onDone()
            }
        }
        ad.show(activity)
    }

    private fun showOpenAd(place: String, onDone: () -> Unit) {
        val ad = openAd?.takeIf { System.currentTimeMillis() - openLoadedAt < FOUR_HOURS }
        if (ad == null || showing) {
            if (place != PLACE_EXIT) log(AnalyticsEvent.AD_FAIL, Value.APP_OPEN, place)
            loadOpenAd()
            onDone(); return
        }
        showing = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                val now = System.currentTimeMillis()
                lastShownAt = now
                scope.launch { user.setLastAdShownAt(now) }
                if (place != PLACE_EXIT) log(AnalyticsEvent.AD_SHOW, Value.APP_OPEN, place)
            }

            override fun onAdDismissedFullScreenContent() {
                openAd = null; showing = false; loadOpenAd(); onDone()
            }

            override fun onAdFailedToShowFullScreenContent(e: AdError) {
                Timber.e("앱 오픈 광고 보여 주기 실패 $e")
                if (place != PLACE_EXIT) log(AnalyticsEvent.AD_FAIL, Value.APP_OPEN, place)
                openAd = null; showing = false; loadOpenAd(); onDone()
            }
        }
        ad.show(activity)
    }

    private fun loadOpenAd() {
        if (openLoading || openAd != null) return
        openLoading = true
        AppOpenAd.load(activity, BuildConfig.AD_FULL_OPENING_ID, AdRequest.Builder().build(), object : AppOpenAd.AppOpenAdLoadCallback() {
            override fun onAdLoaded(ad: AppOpenAd) {
                openAd = ad; openLoadedAt = System.currentTimeMillis(); openLoading = false
            }

            override fun onAdFailedToLoad(e: LoadAdError) {
                Timber.e("앱 오픈 광고 불러오기 실패 ${e.message}"); openLoading = false
            }
        })
    }

    private fun loadInterstitial() {
        if (interstitialLoading || interstitial != null) return
        interstitialLoading = true
        InterstitialAd.load(activity, BuildConfig.AD_FULL_PAGE_ID, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad; interstitialLoading = false }
            override fun onAdFailedToLoad(e: LoadAdError) { Timber.e("전면 광고 불러오기 실패 ${e.message}"); interstitialLoading = false }
        })
    }

    private fun log(event: String, type: String, place: String) =
        analytics.log(event, mapOf(Param.AD_TYPE to type, Param.PLACE to place))

    companion object {
        const val PLACE_LUCKY = "lucky_draw"
        const val PLACE_GOSU = "gosu_draw"
        const val PLACE_QR = "qr"
        /** 종료 광고는 이벤트 목록에 장소가 없어 기록하지 않는다(0018) */
        private const val PLACE_EXIT = "exit"
        private const val FOUR_HOURS = 4 * 60 * 60 * 1000L
    }
}

val LocalAds = staticCompositionLocalOf<AdController?> { null }
