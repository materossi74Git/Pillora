package com.example.widget

import android.content.Context

object WidgetPreferences {
    private const val PREFS_NAME = "pillora_widget_prefs"
    private const val KEY_SELECTED_PROFILE_ID = "selected_profile_id"
    private const val KEY_PRIVACY_MODE = "widget_privacy_mode"

    fun getSelectedProfileId(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_SELECTED_PROFILE_ID, -1L)
    }

    fun setSelectedProfileId(context: Context, profileId: Long) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_SELECTED_PROFILE_ID, profileId)
            .apply()
    }

    fun isPrivacyModeEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_PRIVACY_MODE, false)
    }

    fun setPrivacyModeEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PRIVACY_MODE, enabled)
            .apply()
    }
}
