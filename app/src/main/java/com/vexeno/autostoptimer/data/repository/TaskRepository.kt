package com.vexeno.autostoptimer.data.repository

import com.vexeno.autostoptimer.domain.model.StopTask
import com.vexeno.autostoptimer.domain.model.TaskStatus

interface TaskRepository {
    fun upsert(task: StopTask): Long

    fun getById(taskId: Long): StopTask?

    fun getAll(): List<StopTask>

    fun getPendingTasks(): List<StopTask>

    fun hasActiveTasks(): Boolean

    fun delete(taskId: Long): Int

    fun updateStatus(taskId: Long, status: TaskStatus, lastError: String? = null): Int

    fun updateRecoveredFlag(taskId: Long, recoveredAfterBoot: Boolean): Int
}
