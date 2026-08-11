package com.vexeno.autostoptimer

import android.app.Application
import com.vexeno.autostoptimer.app.AppContainer
import com.vexeno.autostoptimer.app.AppDebugLogStore
import com.vexeno.autostoptimer.scheduler.TaskRecoveryWorker

class AutoStopTimerApp : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        val debugLogStore = AppDebugLogStore(this)
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            debugLogStore.appendThrowable("Uncaught exception on ${thread.name}", throwable)
            defaultHandler?.uncaughtException(thread, throwable)
        }
        appContainer = AppContainer(this, debugLogStore)
        TaskRecoveryWorker.enqueue(this)
    }
}
