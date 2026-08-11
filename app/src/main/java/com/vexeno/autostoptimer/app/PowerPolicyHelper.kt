package com.vexeno.autostoptimer.app

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat

class PowerPolicyHelper(private val context: Context) {
    private val appContext = context.applicationContext

    fun status(): ReliabilityStatus = ReliabilityStatus(
        isNotificationAllowed = isNotificationAllowed(),
        canScheduleExactAlarms = canScheduleExactAlarms(),
        isIgnoringBatteryOptimizations = isIgnoringBatteryOptimizations()
    )

    fun isNotificationAllowed(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    fun canScheduleExactAlarms(): Boolean {
        val alarmManager = appContext.getSystemService(AlarmManager::class.java)
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    }

    fun isIgnoringBatteryOptimizations(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true
        val powerManager = appContext.getSystemService(PowerManager::class.java)
        return powerManager.isIgnoringBatteryOptimizations(appContext.packageName)
    }

    fun openNotificationSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, appContext.packageName)
            }
        } else {
            appDetailsIntent()
        }
        startSettingsActivity(intent)
    }

    fun openExactAlarmSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${appContext.packageName}")
            }
        } else {
            appDetailsIntent()
        }
        startSettingsActivity(intent)
    }

    fun requestIgnoreBatteryOptimizations() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !isIgnoringBatteryOptimizations()) {
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${appContext.packageName}")
            }
        } else {
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        }
        startSettingsActivity(intent)
    }

    fun openAppDetailsSettings() {
        startSettingsActivity(appDetailsIntent())
    }

    private fun appDetailsIntent(): Intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.parse("package:${appContext.packageName}")
    }

    private fun startSettingsActivity(intent: Intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { appContext.startActivity(intent) }
            .onFailure { appContext.startActivity(appDetailsIntent().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    data class ReliabilityStatus(
        val isNotificationAllowed: Boolean = false,
        val canScheduleExactAlarms: Boolean = false,
        val isIgnoringBatteryOptimizations: Boolean = false
    ) {
        val isReady: Boolean
            get() = isNotificationAllowed && canScheduleExactAlarms && isIgnoringBatteryOptimizations
    }
}
