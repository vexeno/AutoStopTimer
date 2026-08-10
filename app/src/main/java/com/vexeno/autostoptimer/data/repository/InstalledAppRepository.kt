package com.vexeno.autostoptimer.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.vexeno.autostoptimer.domain.model.InstalledApp

class InstalledAppRepository(context: Context) {
    private val appContext = context.applicationContext
    private val packageManager = appContext.packageManager

    @Volatile
    private var cached: List<InstalledApp>? = null

    fun getInstalledApps(force: Boolean = false): List<InstalledApp> {
        cached?.let { if (!force) return it }
        val installedApps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .asSequence()
            .filterNot { it.packageName == appContext.packageName }
            .map { applicationInfo ->
                val label = applicationInfo.loadLabel(packageManager).toString()
                    .ifBlank { applicationInfo.packageName }
                val icon = runCatching { applicationInfo.loadIcon(packageManager) }
                    .getOrElse { packageManager.defaultActivityIcon }
                val isSystemApp =
                    applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0 ||
                        applicationInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP != 0
                InstalledApp(
                    label = label,
                    packageName = applicationInfo.packageName,
                    icon = icon,
                    isSystemApp = isSystemApp
                )
            }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
            .toList()
        cached = installedApps
        return installedApps
    }
}
