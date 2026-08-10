package com.vexeno.autostoptimer.app

import android.content.Context
import com.vexeno.autostoptimer.domain.model.InstalledApp
import com.vexeno.autostoptimer.domain.model.RecentApp

class RecentAppStore(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getRecent(): List<RecentApp> {
        val raw = preferences.getString(KEY_RECENT, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(ENTRY_SEPARATOR)
            .mapNotNull { entry ->
                val parts = entry.split(FIELD_SEPARATOR)
                if (parts.size != FIELD_COUNT) return@mapNotNull null
                RecentApp(
                    label = parts[0],
                    packageName = parts[1],
                    isSystemApp = parts[2].toBooleanStrictOrNull() ?: false
                )
            }
            .filter { it.packageName.isNotBlank() }
            .take(MAX_RECENT)
    }

    fun remember(app: InstalledApp): List<RecentApp> {
        val recentApp = RecentApp(
            label = app.label,
            packageName = app.packageName,
            isSystemApp = app.isSystemApp
        )
        val updated = listOf(recentApp) + getRecent().filterNot { it.packageName == app.packageName }
        val trimmed = updated.take(MAX_RECENT)
        preferences.edit().putString(KEY_RECENT, encode(trimmed)).apply()
        return trimmed
    }

    private fun encode(apps: List<RecentApp>): String = apps.joinToString(ENTRY_SEPARATOR) { app ->
        listOf(app.label, app.packageName, app.isSystemApp.toString()).joinToString(FIELD_SEPARATOR)
    }

    companion object {
        private const val PREFS_NAME = "recent_apps"
        private const val KEY_RECENT = "recent_apps"
        private const val MAX_RECENT = 5
        private const val FIELD_COUNT = 3
        private const val ENTRY_SEPARATOR = ""
        private const val FIELD_SEPARATOR = ""
    }
}
