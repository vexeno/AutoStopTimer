package com.vexeno.autostoptimer.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.vexeno.autostoptimer.MainActivity
import com.vexeno.autostoptimer.R
import com.vexeno.autostoptimer.app.AppContainer
import com.vexeno.autostoptimer.app.AppDebugLogStore
import com.vexeno.autostoptimer.domain.model.TaskStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TaskGuardService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var appContainer: AppContainer
    private lateinit var debugLogStore: AppDebugLogStore

    override fun onCreate() {
        super.onCreate()
        debugLogStore = AppDebugLogStore(this)
        appContainer = AppContainer(this, debugLogStore)
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val isRefreshOnly = intent?.action == ACTION_REFRESH
        val taskId = intent?.getLongExtra(EXTRA_TASK_ID, -1L) ?: -1L
        if (!isRefreshOnly) {
            startForeground(NOTIFICATION_ID, buildNotification())
        }
        debugLogStore.append("guard service start taskId=$taskId refresh=$isRefreshOnly")
        serviceScope.launch {
            try {
                if (isRefreshOnly) {
                    refreshOrStop()
                    return@launch
                }
                if (taskId > 0L) {
                    appContainer.taskExecutionManager.execute(taskId)
                } else {
                    appContainer.taskExecutionManager.recoverPendingTasks()
                }
                updateNotification()
            } catch (throwable: Throwable) {
                debugLogStore.appendThrowable("guard service failed", throwable)
            } finally {
                stopIfNoActiveTasks()
            }
        }
        return if (isRefreshOnly) START_NOT_STICKY else START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private suspend fun refreshOrStop() {
        val hasActiveTasks = withContext(Dispatchers.IO) {
            appContainer.taskRepository.hasActiveTasks()
        }
        if (hasActiveTasks) {
            startForeground(NOTIFICATION_ID, buildNotification())
            updateNotification()
        } else {
            stopIfNoActiveTasks()
        }
    }

    private fun updateNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification())
    }

    private suspend fun stopIfNoActiveTasks() {
        val hasActiveTasks = withContext(Dispatchers.IO) {
            appContainer.taskRepository.hasActiveTasks()
        }
        if (!hasActiveTasks) {
            debugLogStore.append("guard service stop: no active tasks")
            getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
            stopSelf()
        } else {
            debugLogStore.append("guard service keep alive: active tasks remain")
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "任务保活",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "有定时任务时保持 AutoStop Timer 可靠执行"
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val activeCount = appContainer.taskRepository.getPendingTasks().count { task ->
            task.status == TaskStatus.PENDING || task.status == TaskStatus.RUNNING
        }
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_app_logo)
            .setContentTitle("AutoStop Timer 正在守护任务")
            .setContentText("$activeCount 个任务等待执行，到点后自动停止目标应用")
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setOngoing(true)
            .setShowWhen(false)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "task_guard_v2"
        private const val NOTIFICATION_ID = 3001
        private const val ACTION_REFRESH = "com.vexeno.autostoptimer.action.REFRESH_TASK_GUARD"
        const val EXTRA_TASK_ID = "extra_task_id"

        fun start(context: Context, taskId: Long? = null) {
            val appContext = context.applicationContext
            val intent = Intent(appContext, TaskGuardService::class.java).apply {
                taskId?.let { putExtra(EXTRA_TASK_ID, it) }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                appContext.startForegroundService(intent)
            } else {
                appContext.startService(intent)
            }
        }

        fun refresh(context: Context) {
            val appContext = context.applicationContext
            val intent = Intent(appContext, TaskGuardService::class.java).apply {
                action = ACTION_REFRESH
            }
            appContext.startService(intent)
        }
    }
}
