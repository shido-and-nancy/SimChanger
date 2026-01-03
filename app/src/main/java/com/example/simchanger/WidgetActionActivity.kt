package com.example.simchanger

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings

class WidgetActionActivity : Activity() {

    private var hasLaunchedSettings = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // No UI needed
        
        if (savedInstanceState == null) {
            // Update widget immediately when tapped
            triggerWidgetUpdate()

            val intent = Intent(Settings.ACTION_WIRELESS_SETTINGS)
            // Use startActivityForResult to know when it returns, 
            // though for Settings, onResume check is often more reliable/standard 
            // since they might not set result.
            startActivity(intent)
            hasLaunchedSettings = true
        }
    }

    override fun onResume() {
        super.onResume()
        if (!hasLaunchedSettings) {
            // We returned from settings (or weren't first launch)
            triggerWidgetUpdate()
            finish()
        } else {
            // First launch, just flipped the flag so next onResume knows we are returning
            hasLaunchedSettings = false
        }
    }

    private fun triggerWidgetUpdate() {
        val intent = Intent(this, SimpleWidget::class.java)
        intent.action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
        
        val appWidgetManager = AppWidgetManager.getInstance(this)
        val ids = appWidgetManager.getAppWidgetIds(
            ComponentName(this, SimpleWidget::class.java)
        )
        
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        sendBroadcast(intent)
    }
}
