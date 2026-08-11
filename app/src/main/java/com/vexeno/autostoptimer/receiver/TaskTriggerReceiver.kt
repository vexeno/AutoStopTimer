package com.vexeno.autostoptimer.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.vexeno.autostoptimer.app.AppDebugLogStore
import com.vexeno.autostoptimer.service.TaskGuardService

class TaskTriggerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        if (taskId <= 0L) {
            Log.w(TAG, "Ignoring invalid task trigger")
            return
        }

        val debugLogStore = AppDebugLogStore(context)
        runCatching {
            debugLogStore.append("receiver start guard taskId=$taskId")
            TaskGuardService.start(context, taskId)
        }.onFailure { throwable ->
            debugLogStore.appendThrowable("receiver failed taskId=$taskId", throwable)
            Log.e(TAG, "Failed to start guard for taskId=$taskId", throwable)
        }
    }

    companion object {
        private const val TAG = "TaskTriggerReceiver"
        const val EXTRA_TASK_ID = "extra_task_id"
    }
}
