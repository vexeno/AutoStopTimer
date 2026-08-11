package com.vexeno.autostoptimer.presentation

import android.app.Application
import android.graphics.drawable.Drawable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vexeno.autostoptimer.AutoStopTimerApp
import com.vexeno.autostoptimer.data.repository.InstalledAppRepository
import com.vexeno.autostoptimer.domain.model.DurationUnit
import com.vexeno.autostoptimer.domain.model.ExecutionLog
import com.vexeno.autostoptimer.domain.model.ExecutorType
import com.vexeno.autostoptimer.domain.model.InstalledApp
import com.vexeno.autostoptimer.domain.model.RecentApp
import com.vexeno.autostoptimer.domain.model.StopTask
import com.vexeno.autostoptimer.domain.model.TaskStatus
import com.vexeno.autostoptimer.executor.ShizukuExecutor
import com.vexeno.autostoptimer.presentation.theme.ThemePreset
import com.vexeno.autostoptimer.scheduler.TaskRecoveryWorker
import com.vexeno.autostoptimer.service.TaskGuardService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val appContainer = (application as AutoStopTimerApp).appContainer
    private val installedAppRepository = InstalledAppRepository(application)

    val apps = mutableStateListOf<InstalledApp>()
    val tasks = mutableStateListOf<StopTask>()
    val logs = mutableStateListOf<ExecutionLog>()
    val appDebugLogs = mutableStateListOf<String>()
    val recentApps = mutableStateListOf<RecentApp>()

    var selectedTab by mutableStateOf(MainTab.Home)
        private set
    var executorType by mutableStateOf(ExecutorType.NONE)
        private set
    var searchQuery by mutableStateOf("")
        private set
    var appScopeFilter by mutableStateOf(AppScopeFilter.ALL)
        private set
    var isLoadingApps by mutableStateOf(false)
        private set
    var selectedApp by mutableStateOf<InstalledApp?>(null)
        private set
    var durationValue by mutableStateOf("30")
        private set
    var durationUnit by mutableStateOf(DurationUnit.MINUTES)
        private set
    var actionForceStop by mutableStateOf(true)
        private set
    var actionNotify by mutableStateOf(true)
        private set
    var statusMessage by mutableStateOf("准备就绪")
        private set
    var shizukuStatus by mutableStateOf("正在检测 Shizuku")
        private set
    var themeKey by mutableStateOf(ThemePreset.DEFAULT)
        private set
    var reliabilityStatus by mutableStateOf(appContainer.powerPolicyHelper.status())
        private set
    var hideFromRecents by mutableStateOf(appContainer.appSettingsStore.isHideFromRecentsEnabled())
        private set

    val filteredApps: List<InstalledApp>
        get() {
            val query = searchQuery.trim()
            return apps.filter { app ->
                val matchesScope = when (appScopeFilter) {
                    AppScopeFilter.ALL -> true
                    AppScopeFilter.USER -> !app.isSystemApp
                    AppScopeFilter.SYSTEM -> app.isSystemApp
                }
                val matchesQuery = query.isBlank() ||
                    app.label.contains(query, ignoreCase = true) ||
                    app.packageName.contains(query, ignoreCase = true)
                matchesScope && matchesQuery
            }
        }

    val nextPendingTask: StopTask?
        get() = tasks
            .filter { task ->
                (task.status == TaskStatus.PENDING || task.status == TaskStatus.RUNNING) &&
                    task.triggerAtMillis > System.currentTimeMillis()
            }
            .minByOrNull { it.triggerAtMillis }

    init {
        themeKey = appContainer.appThemeStore.getCurrent()
        loadRecentApps()
        refreshAll()
    }

    fun selectTab(tab: MainTab) {
        selectedTab = tab
        if (tab == MainTab.Apps && apps.isEmpty()) {
            loadApps()
        }
        if (tab == MainTab.Settings) {
            loadLogs()
            loadAppDebugLogs()
        }
        if (tab == MainTab.Tasks) {
            loadTasks()
        }
    }

    fun setTheme(preset: ThemePreset) {
        themeKey = preset
        appContainer.appThemeStore.setCurrent(preset)
    }

    fun updateHideFromRecents(value: Boolean) {
        hideFromRecents = value
        appContainer.appSettingsStore.setHideFromRecentsEnabled(value)
        statusMessage = if (value) "已隐藏最近任务卡片" else "已显示最近任务卡片"
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun updateAppScopeFilter(filter: AppScopeFilter) {
        appScopeFilter = filter
    }

    fun selectApp(app: InstalledApp) {
        rememberRecentApp(app)
        selectedApp = app
        selectedTab = MainTab.Create
        statusMessage = "已选择 ${app.label}"
    }

    fun selectRecentApp(app: RecentApp) {
        val installedApp = apps.firstOrNull { it.packageName == app.packageName }
            ?: InstalledApp(
                label = app.label,
                packageName = app.packageName,
                icon = iconForPackage(app.packageName),
                isSystemApp = app.isSystemApp
            )
        selectApp(installedApp)
    }

    fun loadRecentApps() {
        recentApps.clear()
        recentApps.addAll(appContainer.recentAppStore.getRecent())
    }

    private fun rememberRecentApp(app: InstalledApp) {
        recentApps.clear()
        recentApps.addAll(appContainer.recentAppStore.remember(app))
    }

    fun updateDurationValue(value: String) {
        durationValue = value.filter { it.isDigit() }.take(4)
    }

    fun updateDurationUnit(value: DurationUnit) {
        durationUnit = value
    }

    fun updateForceStop(value: Boolean) {
        actionForceStop = value
    }

    fun updateNotify(value: Boolean) {
        actionNotify = value
    }

    fun requestShizukuPermission() {
        val requested = appContainer.shizukuExecutor.requestPermissionIfNeeded(ShizukuExecutor.PERMISSION_REQUEST_CODE)
        statusMessage = if (requested) {
            "已请求 Shizuku 授权，请在弹窗中允许"
        } else {
            appContainer.shizukuExecutor.statusText()
        }
        refreshExecutor()
    }

    fun createTask() {
        val app = selectedApp ?: run {
            statusMessage = "请先选择应用"
            selectedTab = MainTab.Apps
            return
        }
        val duration = durationValue.toLongOrNull()?.coerceAtLeast(1L) ?: run {
            statusMessage = "请输入有效时长"
            return
        }
        val nowMillis = System.currentTimeMillis()
        val triggerAtMillis = nowMillis + duration * durationUnit.millisMultiplier
        val task = StopTask(
            packageName = app.packageName,
            appName = app.label,
            durationMinutes = ((duration * durationUnit.millisMultiplier) / 60_000L).coerceAtLeast(1L).toInt(),
            triggerAtMillis = triggerAtMillis,
            createdAtMillis = nowMillis,
            status = TaskStatus.PENDING,
            actionForceStop = actionForceStop,
            actionNotify = actionNotify,
            executorType = executorType
        )

        viewModelScope.launch(Dispatchers.IO) {
            val taskId = appContainer.taskRepository.upsert(task)
            if (taskId <= 0L) {
                withContext(Dispatchers.Main) {
                    statusMessage = "任务保存失败"
                }
                return@launch
            }
            appContainer.taskScheduler.schedule(taskId, triggerAtMillis)
            TaskRecoveryWorker.enqueue(getApplication())
            TaskGuardService.start(getApplication())
            withContext(Dispatchers.Main) {
                statusMessage = "已创建 ${app.label} 的定时任务"
                selectedTab = MainTab.Tasks
                selectedApp = null
                loadTasks()
            }
        }
    }

    fun cancelTask(task: StopTask) {
        viewModelScope.launch(Dispatchers.IO) {
            appContainer.taskExecutionManager.cancelTask(task.id)
            TaskGuardService.refresh(getApplication())
            withContext(Dispatchers.Main) {
                statusMessage = "已取消 ${task.appName} 的任务"
                loadTasks()
            }
        }
    }

    fun iconForPackage(packageName: String): Drawable {
        apps.firstOrNull { it.packageName == packageName }?.let { return it.icon }
        val packageManager = getApplication<Application>().packageManager
        return runCatching { packageManager.getApplicationIcon(packageName) }
            .getOrElse { packageManager.defaultActivityIcon }
    }

    fun deleteTask(task: StopTask) {
        tasks.removeAll { it.id == task.id }
        statusMessage = "已删除 ${task.appName} 的任务"
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching {
                appContainer.taskExecutionManager.deleteTask(task.id)
                TaskGuardService.refresh(getApplication())
            }
            if (result.isFailure) {
                withContext(Dispatchers.Main) {
                    statusMessage = "删除失败：${result.exceptionOrNull()?.message ?: "未知错误"}"
                    loadTasks()
                }
            }
        }
    }

    fun refreshAll() {
        refreshReliabilityStatus()
        refreshExecutor()
        loadTasks()
        loadLogs()
        loadAppDebugLogs()
    }

    fun refreshReliabilityStatus() {
        reliabilityStatus = appContainer.powerPolicyHelper.status()
    }

    fun openNotificationSettings() {
        appContainer.powerPolicyHelper.openNotificationSettings()
        statusMessage = "已打开通知设置，请允许 AutoStop Timer 通知"
    }

    fun openExactAlarmSettings() {
        appContainer.powerPolicyHelper.openExactAlarmSettings()
        statusMessage = "已打开精确闹钟设置，请允许精确闹钟"
    }

    fun requestIgnoreBatteryOptimizations() {
        appContainer.powerPolicyHelper.requestIgnoreBatteryOptimizations()
        statusMessage = "已打开电池优化设置，请选择允许或无限制"
    }

    fun openAppDetailsSettings() {
        appContainer.powerPolicyHelper.openAppDetailsSettings()
        statusMessage = "已打开应用详情，请检查自启动、后台运行与电池策略"
    }

    fun refreshExecutor() {
        viewModelScope.launch(Dispatchers.IO) {
            val type = appContainer.taskExecutionManager.currentExecutorType()
            val shizukuText = appContainer.shizukuExecutor.statusText()
            withContext(Dispatchers.Main) {
                executorType = type
                shizukuStatus = shizukuText
            }
        }
    }

    fun loadApps() {
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                isLoadingApps = true
            }
            try {
                val result = installedAppRepository.getInstalledApps()
                withContext(Dispatchers.Main) {
                    apps.clear()
                    apps.addAll(result)
                }
            } finally {
                withContext(Dispatchers.Main) {
                    isLoadingApps = false
                }
            }
        }
    }

    fun refreshApps() {
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                isLoadingApps = true
            }
            try {
                val result = installedAppRepository.getInstalledApps(force = true)
                withContext(Dispatchers.Main) {
                    apps.clear()
                    apps.addAll(result)
                }
            } finally {
                withContext(Dispatchers.Main) {
                    isLoadingApps = false
                }
            }
        }
    }

    fun loadTasks() {
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching { appContainer.taskRepository.getAll() }
            withContext(Dispatchers.Main) {
                result.onSuccess { loadedTasks ->
                    tasks.clear()
                    tasks.addAll(loadedTasks)
                }.onFailure { throwable ->
                    tasks.clear()
                    statusMessage = "任务加载失败：${throwable.message ?: "未知错误"}"
                }
            }
        }
    }

    fun loadLogs() {
        viewModelScope.launch(Dispatchers.IO) {
            val result = appContainer.executionLogRepository.getRecent()
            withContext(Dispatchers.Main) {
                logs.clear()
                logs.addAll(result)
            }
        }
    }

    fun loadAppDebugLogs() {
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching { appContainer.appDebugLogStore.readRecent() }
            withContext(Dispatchers.Main) {
                appDebugLogs.clear()
                appDebugLogs.addAll(result.getOrDefault(emptyList()))
                if (result.isFailure) {
                    statusMessage = "诊断日志读取失败：${result.exceptionOrNull()?.message ?: "未知错误"}"
                }
            }
        }
    }
}

enum class MainTab(val title: String) {
    Home("首页"),
    Apps("应用"),
    Create("创建"),
    Tasks("任务"),
    Settings("设置")
}

enum class AppScopeFilter(val title: String) {
    ALL("全部"),
    USER("用户应用"),
    SYSTEM("系统应用")
}
