package com.example.widget

import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionStartActivity
import com.example.MainActivity
import com.example.data.model.IntakeStatus
import com.example.notification.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object WidgetDeepLinks {
    const val EXTRA_OPEN_TAB = "EXTRA_OPEN_TAB"
    const val EXTRA_OPEN_SUBSCREEN = "EXTRA_OPEN_SUBSCREEN"

    fun openMainAppAction(
        context: Context,
        tab: String? = null,
        subScreen: String? = null
    ): Action {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (tab != null) putExtra(EXTRA_OPEN_TAB, tab)
            if (subScreen != null) putExtra(EXTRA_OPEN_SUBSCREEN, subScreen)
        }
        return actionStartActivity(intent)
    }
}

class MarkDoseTakenAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val medId = parameters[KEY_MED_ID] ?: return
        val schedId = parameters[KEY_SCHED_ID] ?: return
        val dateStr = parameters[KEY_DATE_STR] ?: return
        val timeStr = parameters[KEY_TIME_STR] ?: "08:00"
        val toggleMode = parameters[KEY_TOGGLE_MODE] ?: false
        val currentlyTaken = parameters[KEY_CURRENTLY_TAKEN] ?: false

        val newStatus = if (toggleMode && currentlyTaken) {
            IntakeStatus.PENDING
        } else {
            IntakeStatus.TAKEN
        }

        withContext(Dispatchers.IO) {
            val repo = WidgetDataLoader.getRepository(context)
            repo.markDoseStatus(
                medicationId = medId,
                scheduleId = schedId,
                dateString = dateStr,
                scheduledTime = timeStr,
                newStatus = newStatus
            )
            if (newStatus == IntakeStatus.TAKEN) {
                NotificationHelper.cancelNotification(context, schedId.toInt())
                NotificationHelper.cancelNotification(context, (schedId + 99999).toInt())
            }
            MiaCuraWidgetUpdater.updateAllWidgets(context)
        }
    }

    companion object {
        val KEY_MED_ID = ActionParameters.Key<Long>("med_id")
        val KEY_SCHED_ID = ActionParameters.Key<Long>("sched_id")
        val KEY_DATE_STR = ActionParameters.Key<String>("date_str")
        val KEY_TIME_STR = ActionParameters.Key<String>("time_str")
        val KEY_TOGGLE_MODE = ActionParameters.Key<Boolean>("toggle_mode")
        val KEY_CURRENTLY_TAKEN = ActionParameters.Key<Boolean>("currently_taken")
    }
}

class RefreshWidgetsAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        MiaCuraWidgetUpdater.updateAllWidgets(context)
    }
}
