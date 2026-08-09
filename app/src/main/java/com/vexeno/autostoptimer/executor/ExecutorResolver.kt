package com.vexeno.autostoptimer.executor

import com.vexeno.autostoptimer.domain.executor.CommandExecutor
import com.vexeno.autostoptimer.domain.model.ExecutorType

class ExecutorResolver(
    private val executors: List<CommandExecutor>
) {
    fun resolve(): CommandExecutor? = executors.firstOrNull { it.isAvailable() }

    fun resolveType(): ExecutorType = resolve()?.type ?: ExecutorType.NONE

    fun snapshot(): List<ExecutorType> = executors.map { executor ->
        if (executor.isAvailable()) executor.type else ExecutorType.NONE
    }
}
