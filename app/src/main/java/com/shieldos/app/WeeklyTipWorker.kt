package com.shieldos.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

private const val TIP_CHANNEL_ID = "shieldos_weekly_tips"
private const val TIP_NOTIFICATION_ID = 7311
private const val TIP_WORK_NAME = "shieldos_weekly_safety_tip"
private const val TIP_INDEX_KEY = "weekly_tip_index"

private val SAFETY_TIPS = listOf(
    "Never tell anyone your one-time password, card PIN or CVV, even if they claim to be from your bank.",
    "You do not enter a UPI PIN to receive money. A PIN approves money leaving your account.",
    "If a message creates panic, pause. Contact the bank using the number on your card or official app.",
    "Do not install an APK sent over WhatsApp or Telegram. It may let a stranger control your phone.",
    "A QR code used for receiving money should not ask you to approve a payment or enter your UPI PIN.",
    "Do not trust a link just because it contains a bank name. Check the full website address yourself.",
    "A caller cannot arrest you over a video call. Hang up and contact your local police station yourself.",
    "Never share your screen with a stranger who says they need to help with a refund or bank problem."
)

/** Delivers one short, offline safety reminder when weekly tips are enabled. */
class WeeklyTipWorker(context: Context, parameters: WorkerParameters) : Worker(context, parameters) {

    override fun doWork(): Result {
        val app = applicationContext
        if (!FeaturePreferences.areWeeklyTipsEnabled(app)) return Result.success()
        if (!NotificationManagerCompat.from(app).areNotificationsEnabled()) return Result.success()

        val preferences = app.getSharedPreferences("shieldos_feature_settings", Context.MODE_PRIVATE)
        val index = preferences.getInt(TIP_INDEX_KEY, 0).mod(SAFETY_TIPS.size)
        preferences.edit().putInt(TIP_INDEX_KEY, (index + 1).mod(SAFETY_TIPS.size)).apply()

        val manager = app.getSystemService(NotificationManager::class.java) ?: return Result.success()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    TIP_CHANNEL_ID,
                    "Weekly safety tips",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "One short scam-prevention reminder each week" }
            )
        }

        val openApp = PendingIntent.getActivity(
            app,
            TIP_NOTIFICATION_ID,
            Intent(app, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(app, TIP_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_shield)
            .setContentTitle("ShieldOS weekly safety tip")
            .setContentText(SAFETY_TIPS[index])
            .setStyle(NotificationCompat.BigTextStyle().bigText(SAFETY_TIPS[index]))
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setAutoCancel(true)
            .setContentIntent(openApp)
            .build()
        NotificationManagerCompat.from(app).notify(TIP_NOTIFICATION_ID, notification)
        return Result.success()
    }
}

object WeeklyTipScheduler {

    fun restore(context: Context) {
        if (FeaturePreferences.areWeeklyTipsEnabled(context)) update(context, enabled = true)
    }

    fun update(context: Context, enabled: Boolean) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        if (!enabled) {
            workManager.cancelUniqueWork(TIP_WORK_NAME)
            return
        }

        val request = PeriodicWorkRequestBuilder<WeeklyTipWorker>(7, TimeUnit.DAYS)
            .setInitialDelay(7, TimeUnit.DAYS)
            .build()
        workManager.enqueueUniquePeriodicWork(
            TIP_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
