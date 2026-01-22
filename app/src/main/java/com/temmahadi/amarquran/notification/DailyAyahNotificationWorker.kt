package com.temmahadi.amarquran.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.*
import com.temmahadi.amarquran.MainActivity
import com.temmahadi.amarquran.R
import com.temmahadi.amarquran.widget.DailyAyahManager
import com.temmahadi.amarquran.widget.DailyAyahWidget
import java.util.Calendar
import java.util.concurrent.TimeUnit

/** Worker class that handles daily ayah notifications */
class DailyAyahNotificationWorker(private val context: Context, workerParams: WorkerParameters) :
        Worker(context, workerParams) {

    override fun doWork(): Result {
        // Get new daily ayah
        val dailyAyah = DailyAyahManager.selectNewDailyAyah(context)

        // Show notification
        showDailyAyahNotification(dailyAyah)

        // Update widgets
        DailyAyahWidget.updateAllWidgets(context)

        return Result.success()
    }

    private fun showDailyAyahNotification(ayah: DailyAyahManager.DailyAyah) {
        // Create notification channel (required for Android 8.0+)
        createNotificationChannel()

        // Create intent to open app
        val intent =
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
        val pendingIntent =
                PendingIntent.getActivity(
                        context,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

        // Build the notification
        val notification =
                NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_quran)
                        .setContentTitle("🌙 আজকের আয়াত")
                        .setContentText(ayah.banglaTranslation)
                        .setStyle(
                                NotificationCompat.BigTextStyle()
                                        .bigText(
                                                "${ayah.arabicText}\n\n${ayah.banglaTranslation}\n\n— ${ayah.surahInfo}"
                                        )
                        )
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true)
                        .setColor(context.getColor(R.color.primary))
                        .build()

        // Show the notification
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // Notification permission not granted
            e.printStackTrace()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "আজকের আয়াত"
            val descriptionText = "প্রতিদিন সকালে একটি অনুপ্রেরণামূলক আয়াত পান"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel =
                    NotificationChannel(CHANNEL_ID, name, importance).apply {
                        description = descriptionText
                    }

            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "daily_ayah_channel"
        const val NOTIFICATION_ID = 1001
        private const val WORK_NAME = "daily_ayah_notification_work"

        /** Schedule daily notification at specified hour (default 6 AM) */
        fun scheduleDailyNotification(context: Context, hour: Int = 6, minute: Int = 0) {
            // Calculate delay until next notification time
            val currentTime = Calendar.getInstance()
            val targetTime =
                    Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)

                        // If target time has passed today, schedule for tomorrow
                        if (before(currentTime)) {
                            add(Calendar.DAY_OF_MONTH, 1)
                        }
                    }

            val initialDelay = targetTime.timeInMillis - currentTime.timeInMillis

            // Create work request
            val workRequest =
                    PeriodicWorkRequestBuilder<DailyAyahNotificationWorker>(24, TimeUnit.HOURS)
                            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                            .setConstraints(
                                    Constraints.Builder()
                                            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                                            .build()
                            )
                            .build()

            // Enqueue the work
            WorkManager.getInstance(context)
                    .enqueueUniquePeriodicWork(
                            WORK_NAME,
                            ExistingPeriodicWorkPolicy.UPDATE,
                            workRequest
                    )
        }

        /** Cancel scheduled notifications */
        fun cancelDailyNotification(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }

        /** Check if notifications are enabled */
        fun isNotificationEnabled(context: Context): Boolean {
            val prefs = context.getSharedPreferences("NotificationPrefs", Context.MODE_PRIVATE)
            return prefs.getBoolean("daily_ayah_enabled", true)
        }

        /** Set notification enabled/disabled */
        fun setNotificationEnabled(context: Context, enabled: Boolean) {
            val prefs = context.getSharedPreferences("NotificationPrefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("daily_ayah_enabled", enabled).apply()

            if (enabled) {
                scheduleDailyNotification(context)
            } else {
                cancelDailyNotification(context)
            }
        }

        /** Get notification hour */
        fun getNotificationHour(context: Context): Int {
            val prefs = context.getSharedPreferences("NotificationPrefs", Context.MODE_PRIVATE)
            return prefs.getInt("notification_hour", 6)
        }

        /** Set notification time */
        fun setNotificationTime(context: Context, hour: Int, minute: Int) {
            val prefs = context.getSharedPreferences("NotificationPrefs", Context.MODE_PRIVATE)
            prefs.edit()
                    .putInt("notification_hour", hour)
                    .putInt("notification_minute", minute)
                    .apply()

            // Reschedule with new time
            if (isNotificationEnabled(context)) {
                scheduleDailyNotification(context, hour, minute)
            }
        }
    }
}
