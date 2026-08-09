package com.vexeno.autostoptimer.domain.model

data class StopTask(
    val id: Long = 0,
    val packageName: String,
    val appName: String,
    val durationMinutes: Int,
    val triggerAtMillis: Long,
    val createdAtMillis: Long,
    val status: TaskStatus,
    val actionForceStop: Boolean = true,
    val actionNotify: Boolean = true,
    val executorType: ExecutorType = ExecutorType.NONE,
    val lastError: String? = null,
    val isRecoveredAfterBoot: Boolean = false
)
