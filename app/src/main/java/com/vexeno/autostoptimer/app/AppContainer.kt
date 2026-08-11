package com.vexeno.autostoptimer.app

import android.content.Context
import com.vexeno.autostoptimer.data.repository.ExecutionLogRepository
import com.vexeno.autostoptimer.data.repository.SQLiteExecutionLogRepository
import com.vexeno.autostoptimer.data.repository.SQLiteTaskRepository
import com.vexeno.autostoptimer.data.repository.TaskRepository
import com.vexeno.autostoptimer.domain.executor.CommandExecutor
import com.vexeno.autostoptimer.executor.ExecutorResolver
import com.vexeno.autostoptimer.executor.RootExecutor
import com.vexeno.autostoptimer.executor.ShizukuExecutor
import com.vexeno.autostoptimer.scheduler.TaskExecutionManager
import com.vexeno.autostoptimer.scheduler.TaskScheduler

class AppContainer(
    context: Context,
    debugLogStore: AppDebugLogStore = AppDebugLogStore(context)
) {
    private val appContext = context.applicationContext

    val taskRepository: TaskRepository = SQLiteTaskRepository(appContext)
    val executionLogRepository: ExecutionLogRepository = SQLiteExecutionLogRepository(appContext)
    val taskScheduler: TaskScheduler = TaskScheduler(appContext)
    val appDebugLogStore: AppDebugLogStore = debugLogStore
    val appThemeStore: AppThemeStore = AppThemeStore(appContext)
    val appSettingsStore: AppSettingsStore = AppSettingsStore(appContext)
    val recentAppStore: RecentAppStore = RecentAppStore(appContext)
    val powerPolicyHelper: PowerPolicyHelper = PowerPolicyHelper(appContext)
    val shizukuExecutor = ShizukuExecutor(debugLogStore)
    private val executors: List<CommandExecutor> = listOf(
        RootExecutor(),
        shizukuExecutor
    )
    val executorResolver: ExecutorResolver = ExecutorResolver(executors)
    val taskExecutionManager: TaskExecutionManager = TaskExecutionManager(
        appContext,
        taskRepository,
        executionLogRepository,
        taskScheduler,
        executorResolver,
        debugLogStore
    )
}
