package com.vexeno.autostoptimer.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.vexeno.autostoptimer.app.AppContainer
import com.vexeno.autostoptimer.app.AppDebugLogStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TaskTriggerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        if (taskId <= 0L) {
            Log.w(TAG, "Ignoring invalid task trigger")
            return
        }

        val pendingResult = goAsync()
        val debugLogStore = AppDebugLogStore(context)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                debugLogStore.append("receiver execute taskId=$taskId")
                AppContainer(context, debugLogStore).taskExecutionManager.execute(taskId)
            } catch (throwable: Throwable) {
                debugLogStore.appendThrowable("receiver failed taskId=$taskId", throwable)
                Log.e(TAG, "Failed to execute taskId=$taskId", throwable)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "TaskTriggerReceiver"
        const val EXTRA_TASK_ID = "extra_task_id"
    }
}
