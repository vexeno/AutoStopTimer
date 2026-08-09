package com.vexeno.autostoptimer.domain.executor

data class ExecResult(
    val success: Boolean,
    val command: String,
    val output: String? = null,
    val error: String? = null
)
