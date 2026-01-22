package com.temmahadi.amarquran.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Receiver to reschedule daily notifications after device boot */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Reschedule notifications if they were enabled
            if (DailyAyahNotificationWorker.isNotificationEnabled(context)) {
                val hour = DailyAyahNotificationWorker.getNotificationHour(context)
                DailyAyahNotificationWorker.scheduleDailyNotification(context, hour)
            }
        }
    }
}
