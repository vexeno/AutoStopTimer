package com.vexeno.autostoptimer.scheduler

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.vexeno.autostoptimer.app.AppContainer
import com.vexeno.autostoptimer.app.AppDebugLogStore
import com.vexeno.autostoptimer.service.TaskGuardService
import java.util.concurrent.TimeUnit

class TaskRecoveryWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val debugLogStore = AppDebugLogStore(applicationContext)
        return runCatching {
            debugLogStore.append("recovery worker start")
            AppContainer(applicationContext, debugLogStore).taskExecutionManager.recoverPendingTasks()
            val hasActiveTasks = AppContainer(applicationContext, debugLogStore).taskRepository.hasActiveTasks()
            if (hasActiveTasks) {
                TaskGuardService.start(applicationContext)
            }
            debugLogStore.append("recovery worker done active=$hasActiveTasks")
            Result.success()
        }.getOrElse { throwable ->
            debugLogStore.appendThrowable("recovery worker failed", throwable)
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "task_recovery"

        fun enqueue(context: Context) {
            val request = PeriodicWorkRequestBuilder<TaskRecoveryWorker>(15, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }
}
