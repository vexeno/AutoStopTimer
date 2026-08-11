package com.vexeno.autostoptimer.app

import android.content.Context

class AppSettingsStore(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isHideFromRecentsEnabled(): Boolean = preferences.getBoolean(KEY_HIDE_FROM_RECENTS, false)

    fun setHideFromRecentsEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_HIDE_FROM_RECENTS, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "app_settings"
        private const val KEY_HIDE_FROM_RECENTS = "hide_from_recents"
    }
}
