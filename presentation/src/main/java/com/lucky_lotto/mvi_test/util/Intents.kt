package com.lucky_lotto.mvi_test.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import timber.log.Timber

/** 휴대폰의 다른 앱 · 기능을 여는 일 */
object Intents {
    /** 복사. 안드로이드 13부터는 휴대폰이 직접 「복사됨」을 보여 주므로 true 를 돌려주지 않는다 */
    fun copy(context: Context, text: String): Boolean {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("행운 로또 추첨", text))
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
    }

    fun share(context: Context, text: String) {
        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
        safe(context, Intent.createChooser(send, "번호 보내기"))
    }

    fun openStore(context: Context) {
        val pkg = context.packageName.removeSuffix(".dev")
        if (!safe(context, Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")))) {
            safe(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg")))
        }
    }

    fun mail(context: Context, to: String, subject: String) {
        safe(context, Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
            putExtra(Intent.EXTRA_SUBJECT, subject)
        })
    }

    fun appSettings(context: Context) =
        safe(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)))

    /** 휴대폰 지도 앱으로 길찾기. 지도 앱이 없으면 구글 지도 웹 */
    fun directions(context: Context, name: String, lat: Double, lng: Double) {
        val geo = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(name)})")
        if (!safe(context, Intent(Intent.ACTION_VIEW, geo))) {
            safe(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lng")))
        }
    }

    private fun safe(context: Context, intent: Intent): Boolean = try {
        if (context !is android.app.Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent); true
    } catch (e: ActivityNotFoundException) {
        Timber.e(e); false
    }

    @Suppress("DEPRECATION")
    fun vibrate(context: Context, ms: Long = 100) {
        runCatching {
            val v = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager).defaultVibrator
            } else context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) v.vibrate(android.os.VibrationEffect.createOneShot(ms, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
            else v.vibrate(ms)
        }
    }
}
