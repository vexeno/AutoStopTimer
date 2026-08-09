package com.vexeno.autostoptimer.data.repository

import android.content.Context
import android.content.pm.PackageManager
import com.vexeno.autostoptimer.domain.model.InstalledApp

class InstalledAppRepository(context: Context) {
    private val appContext = context.applicationContext
    private val packageManager = appContext.packageManager

    @Volatile
    private var cached: List<InstalledApp>? = null

    fun getLaunchableApps(force: Boolean = false): List<InstalledApp> {
        cached?.let { if (!force) return it }
        val launchIntentPackages = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .asSequence()
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .filterNot { it.packageName == appContext.packageName }
            .map { applicationInfo ->
                InstalledApp(
                    label = applicationInfo.loadLabel(packageManager).toString(),
                    packageName = applicationInfo.packageName,
                    icon = applicationInfo.loadIcon(packageManager)
                )
            }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
            .toList()
        cached = launchIntentPackages
        return launchIntentPackages
    }
}
