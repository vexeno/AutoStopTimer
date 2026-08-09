package com.vexeno.autostoptimer.domain.executor

import com.vexeno.autostoptimer.domain.model.ExecutorType

interface CommandExecutor {
    val type: ExecutorType

    fun isAvailable(): Boolean

    suspend fun executeForceStop(packageName: String): ExecResult
}
