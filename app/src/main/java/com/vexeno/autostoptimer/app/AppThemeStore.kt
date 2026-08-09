package com.vexeno.autostoptimer.app

import android.content.Context
import com.vexeno.autostoptimer.presentation.theme.ThemePreset

class AppThemeStore(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getCurrent(): ThemePreset =
        ThemePreset.fromKey(preferences.getString(KEY_THEME, null))

    fun setCurrent(preset: ThemePreset) {
        preferences.edit().putString(KEY_THEME, preset.key).apply()
    }

    companion object {
        private const val PREFS_NAME = "app_theme"
        private const val KEY_THEME = "theme_preset"
    }
}
