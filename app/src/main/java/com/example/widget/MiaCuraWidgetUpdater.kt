package com.example.widget

import android.content.Context
import android.util.Log
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object MiaCuraWidgetUpdater {

    private const val TAG = "MiaCuraWidgetUpdater"

    suspend fun updateAllWidgets(context: Context) {
        val appContext = context.applicationContext
        try {
            NextDoseWidget().updateAll(appContext)
        } catch (e: Exception) {
            Log.e(TAG, "Failed updating NextDoseWidget", e)
        }
        try {
            DailyChecklistWidget().updateAll(appContext)
        } catch (e: Exception) {
            Log.e(TAG, "Failed updating DailyChecklistWidget", e)
        }
        try {
            CareSummaryWidget().updateAll(appContext)
        } catch (e: Exception) {
            Log.e(TAG, "Failed updating CareSummaryWidget", e)
        }
    }

    fun triggerAsyncUpdate(context: Context) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            updateAllWidgets(appContext)
        }
    }
}
