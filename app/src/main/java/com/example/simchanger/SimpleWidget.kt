package com.example.simchanger

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.util.Log
import android.widget.RemoteViews

class SimpleWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("SimpleWidget", "onReceive: ${intent.action}")
        super.onReceive(context, intent)

        if (intent.action == "android.telephony.action.DEFAULT_DATA_SUBSCRIPTION_CHANGED" ||
            intent.action == "android.telephony.action.DEFAULT_SUBSCRIPTION_CHANGED" ||
            intent.action == Intent.ACTION_LOCALE_CHANGED
        ) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(
                    context,
                    SimpleWidget::class.java
                )
            )
            for (appWidgetId in appWidgetIds) {
                updateWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(
            context.packageName,
            R.layout.widget_simple
        )

        val text = getCurrentDataSimInfo(context)
        views.setTextViewText(R.id.widgetText, text)

        val intent = Intent(context, WidgetActionActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widgetRoot, pendingIntent)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }



    private fun getCurrentDataSimInfo(context: Context): String {
        try {
            val subManager =
                context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE)
                        as SubscriptionManager

            val dataSubId = SubscriptionManager.getDefaultDataSubscriptionId()

            if (dataSubId == SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
                return "データSIM\r\n不明"
            }

            val subInfo = subManager.getActiveSubscriptionInfo(dataSubId)
                ?: return "データSIM\r\n不明"

            val simSlot = subInfo.simSlotIndex + 1
            val carrier = subInfo.carrierName ?: "不明"

            return "データSIM\r\nSIM$simSlot\n$carrier"
        } catch (e: SecurityException) {
            return "権限が必要です\nタップして設定"
        }
    }
}