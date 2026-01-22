package com.temmahadi.amarquran.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.temmahadi.amarquran.MainActivity
import com.temmahadi.amarquran.R

/** Daily Ayah Widget Provider Shows a beautiful daily ayah on the home screen */
class DailyAyahWidget : AppWidgetProvider() {

    override fun onUpdate(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
    ) {
        // Update all widgets
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // First widget created
        super.onEnabled(context)
    }

    override fun onDisabled(context: Context) {
        // Last widget removed
        super.onDisabled(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        if (intent.action == ACTION_REFRESH) {
            // Refresh widget when refresh button is clicked
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds =
                    appWidgetManager.getAppWidgetIds(
                            ComponentName(context, DailyAyahWidget::class.java)
                    )
            onUpdate(context, appWidgetManager, appWidgetIds)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.temmahadi.amarquran.REFRESH_WIDGET"

        /** Update a single widget instance */
        internal fun updateAppWidget(
                context: Context,
                appWidgetManager: AppWidgetManager,
                appWidgetId: Int
        ) {
            // Get the daily ayah from storage
            val dailyAyah = DailyAyahManager.getDailyAyah(context)

            // Create RemoteViews
            val views = RemoteViews(context.packageName, R.layout.widget_daily_ayah)

            // Set the ayah text
            views.setTextViewText(R.id.tvWidgetAyahArabic, dailyAyah.arabicText)
            views.setTextViewText(R.id.tvWidgetAyahBangla, dailyAyah.banglaTranslation)
            views.setTextViewText(R.id.tvWidgetSurahInfo, dailyAyah.surahInfo)

            // Set click intent to open app
            val openAppIntent =
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }
            val openAppPendingIntent =
                    PendingIntent.getActivity(
                            context,
                            0,
                            openAppIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
            views.setOnClickPendingIntent(R.id.widgetContainer, openAppPendingIntent)

            // Set refresh button click
            val refreshIntent =
                    Intent(context, DailyAyahWidget::class.java).apply { action = ACTION_REFRESH }
            val refreshPendingIntent =
                    PendingIntent.getBroadcast(
                            context,
                            1,
                            refreshIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
            views.setOnClickPendingIntent(R.id.btnWidgetRefresh, refreshPendingIntent)

            // Update the widget
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        /** Update all widgets (called from notification worker) */
        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds =
                    appWidgetManager.getAppWidgetIds(
                            ComponentName(context, DailyAyahWidget::class.java)
                    )
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }
}
