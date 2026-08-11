package com.vexeno.autostoptimer.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.vexeno.autostoptimer.app.AppDebugLogStore
import com.vexeno.autostoptimer.scheduler.TaskRecoveryWorker
import com.vexeno.autostoptimer.service.TaskGuardService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }

        runCatching {
            AppDebugLogStore(context).append("boot receiver start guard")
            TaskRecoveryWorker.enqueue(context)
            TaskGuardService.start(context)
            Log.i(TAG, "Started task guard after boot")
        }.onFailure { throwable ->
            Log.e(TAG, "Failed to start task guard after boot", throwable)
        }
    }

    companion object {
        private const val TAG = "BootReceiver"
    }
}
