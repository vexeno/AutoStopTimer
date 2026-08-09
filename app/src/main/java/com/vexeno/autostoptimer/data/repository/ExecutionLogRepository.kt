package com.vexeno.autostoptimer.data.repository

import com.vexeno.autostoptimer.domain.model.ExecutionLog

interface ExecutionLogRepository {
    fun insert(log: ExecutionLog): Long

    fun getRecent(limit: Int = 100): List<ExecutionLog>
}
