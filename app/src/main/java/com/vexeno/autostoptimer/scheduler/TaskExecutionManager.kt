package com.vexeno.autostoptimer.scheduler

import android.content.Context
import com.vexeno.autostoptimer.app.AppDebugLogStore
import com.vexeno.autostoptimer.data.repository.ExecutionLogRepository
import com.vexeno.autostoptimer.data.repository.TaskRepository
import com.vexeno.autostoptimer.domain.executor.ExecResult
import com.vexeno.autostoptimer.domain.model.ExecutionLog
import com.vexeno.autostoptimer.domain.model.ExecutorType
import com.vexeno.autostoptimer.domain.model.StopTask
import com.vexeno.autostoptimer.domain.model.TaskStatus
import com.vexeno.autostoptimer.executor.ExecutorResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskExecutionManager(
    context: Context,
    private val taskRepository: TaskRepository,
    private val logRepository: ExecutionLogRepository,
    private val taskScheduler: TaskScheduler,
    private val executorResolver: ExecutorResolver,
    private val debugLogStore: AppDebugLogStore
) {
    private val appContext = context.applicationContext

    suspend fun execute(taskId: Long): ExecResult = withContext(Dispatchers.IO) {
        debugLogStore.append("execute start taskId=$taskId")
        val task = taskRepository.getById(taskId)
            ?: return@withContext ExecResult(false, "task:$taskId", error = "Task not found")

        if (task.status == TaskStatus.CANCELLED || task.status == TaskStatus.COMPLETED) {
            debugLogStore.append("execute ignored taskId=$taskId status=${task.status.name}")
            return@withContext ExecResult(false, "task:$taskId", error = "Task already ${task.status.name}")
        }

        val executor = executorResolver.resolve()
            ?: return@withContext markFailed(taskId, task.packageName, "No executor available")

        debugLogStore.append("executor resolved taskId=$taskId type=${executor.type.name}")
        taskRepository.updateStatus(taskId, TaskStatus.RUNNING, null)
        val result = runCatching {
            if (task.actionForceStop) {
                executor.executeForceStop(task.packageName)
            } else {
                ExecResult(true, "skip force-stop ${task.packageName}", output = "Force-stop disabled")
            }
        }.getOrElse { throwable ->
            debugLogStore.appendThrowable("execute throwable taskId=$taskId", throwable)
            ExecResult(false, "am force-stop ${task.packageName}", error = throwable.message ?: "Execution crashed")
        }
        debugLogStore.append("execute result taskId=$taskId success=${result.success} command=${result.command} output=${result.output.orEmpty()} error=${result.error.orEmpty()}")
        val status = if (result.success) TaskStatus.COMPLETED else TaskStatus.FAILED
        taskRepository.updateStatus(taskId, status, result.error)
        insertLog(task, executor.type, result)

        if (result.success) {
            taskScheduler.cancel(taskId)
        }
        result
    }

    suspend fun recoverPendingTasks() = withContext(Dispatchers.IO) {
        val nowMillis = System.currentTimeMillis()
        taskRepository.getPendingTasks().forEach { task ->
            if (task.triggerAtMillis <= nowMillis) {
                execute(task.id)
            } else {
                taskScheduler.schedule(task.id, task.triggerAtMillis)
                taskRepository.updateRecoveredFlag(task.id, true)
            }
        }
    }

    suspend fun cancelTask(taskId: Long) = withContext(Dispatchers.IO) {
        taskScheduler.cancel(taskId)
        taskRepository.updateStatus(taskId, TaskStatus.CANCELLED, null)
    }

    suspend fun deleteTask(taskId: Long) = withContext(Dispatchers.IO) {
        taskScheduler.cancel(taskId)
        taskRepository.delete(taskId)
    }

    fun currentExecutorType(): ExecutorType = executorResolver.resolveType()

    private fun markFailed(taskId: Long, packageName: String, message: String): ExecResult {
        taskRepository.updateStatus(taskId, TaskStatus.FAILED, message)
        val result = ExecResult(false, "am force-stop $packageName", error = message)
        logRepository.insert(
            ExecutionLog(
                taskId = taskId,
                timeMillis = System.currentTimeMillis(),
                executorType = ExecutorType.NONE,
                command = result.command,
                result = "failed",
                success = false,
                errorMessage = message
            )
        )
        return result
    }

    private fun insertLog(task: StopTask, executorType: ExecutorType, result: ExecResult) {
        logRepository.insert(
            ExecutionLog(
                taskId = task.id,
                timeMillis = System.currentTimeMillis(),
                executorType = executorType,
                command = result.command,
                result = result.output.orEmpty(),
                success = result.success,
                errorMessage = result.error
            )
        )
    }
}
