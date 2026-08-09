package com.vexeno.autostoptimer.domain.model

data class ExecutionLog(
    val id: Long = 0,
    val taskId: Long? = null,
    val timeMillis: Long,
    val executorType: ExecutorType,
    val command: String,
    val result: String,
    val success: Boolean,
    val errorMessage: String? = null
)
