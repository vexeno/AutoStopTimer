package com.vexeno.autostoptimer.data.repository

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.vexeno.autostoptimer.data.local.AutoStopDatabaseHelper
import com.vexeno.autostoptimer.domain.model.ExecutorType
import com.vexeno.autostoptimer.domain.model.StopTask
import com.vexeno.autostoptimer.domain.model.TaskStatus

class SQLiteTaskRepository(context: Context) : TaskRepository {
    private val helper = AutoStopDatabaseHelper(context.applicationContext)

    override fun upsert(task: StopTask): Long {
        val values = taskToValues(task)
        return if (task.id == 0L) {
            helper.writableDatabase.insert(AutoStopDatabaseHelper.TABLE_TASKS, null, values)
        } else {
            helper.writableDatabase.update(
                AutoStopDatabaseHelper.TABLE_TASKS,
                values,
                "${AutoStopDatabaseHelper.COLUMN_TASK_ID}=?",
                arrayOf(task.id.toString())
            ).toLong().let { task.id }
        }
    }

    override fun getById(taskId: Long): StopTask? = helper.readableDatabase.query(
        AutoStopDatabaseHelper.TABLE_TASKS,
        null,
        "${AutoStopDatabaseHelper.COLUMN_TASK_ID}=?",
        arrayOf(taskId.toString()),
        null,
        null,
        null
    ).use { cursor ->
        if (cursor.moveToFirst()) cursorToTask(cursor) else null
    }

    override fun getAll(): List<StopTask> = helper.readableDatabase.query(
        AutoStopDatabaseHelper.TABLE_TASKS,
        null,
        null,
        null,
        null,
        null,
        "${AutoStopDatabaseHelper.COLUMN_TRIGGER_AT_MILLIS} DESC, ${AutoStopDatabaseHelper.COLUMN_TASK_ID} DESC"
    ).use { cursor ->
        buildListFromCursor(cursor)
    }

    override fun getPendingTasks(): List<StopTask> = helper.readableDatabase.query(
        AutoStopDatabaseHelper.TABLE_TASKS,
        null,
        "${AutoStopDatabaseHelper.COLUMN_STATUS} IN (?, ?)",
        activeStatusArgs(),
        null,
        null,
        "${AutoStopDatabaseHelper.COLUMN_TRIGGER_AT_MILLIS} ASC"
    ).use { cursor ->
        buildListFromCursor(cursor)
    }

    override fun hasActiveTasks(): Boolean = helper.readableDatabase.query(
        AutoStopDatabaseHelper.TABLE_TASKS,
        arrayOf(AutoStopDatabaseHelper.COLUMN_TASK_ID),
        "${AutoStopDatabaseHelper.COLUMN_STATUS} IN (?, ?)",
        activeStatusArgs(),
        null,
        null,
        null,
        "1"
    ).use { cursor ->
        cursor.moveToFirst()
    }

    override fun delete(taskId: Long): Int {
        val database = helper.writableDatabase
        database.beginTransaction()
        return try {
            database.delete(
                AutoStopDatabaseHelper.TABLE_EXECUTION_LOGS,
                "${AutoStopDatabaseHelper.COLUMN_LOG_TASK_ID}=?",
                arrayOf(taskId.toString())
            )
            val deletedRows = database.delete(
                AutoStopDatabaseHelper.TABLE_TASKS,
                "${AutoStopDatabaseHelper.COLUMN_TASK_ID}=?",
                arrayOf(taskId.toString())
            )
            database.setTransactionSuccessful()
            deletedRows
        } finally {
            database.endTransaction()
        }
    }

    override fun updateStatus(taskId: Long, status: TaskStatus, lastError: String?): Int {
        val values = ContentValues().apply {
            put(AutoStopDatabaseHelper.COLUMN_STATUS, status.name)
            put(AutoStopDatabaseHelper.COLUMN_LAST_ERROR, lastError)
        }
        return helper.writableDatabase.update(
            AutoStopDatabaseHelper.TABLE_TASKS,
            values,
            "${AutoStopDatabaseHelper.COLUMN_TASK_ID}=?",
            arrayOf(taskId.toString())
        )
    }

    override fun updateRecoveredFlag(taskId: Long, recoveredAfterBoot: Boolean): Int {
        val values = ContentValues().apply {
            put(AutoStopDatabaseHelper.COLUMN_RECOVERED_AFTER_BOOT, if (recoveredAfterBoot) 1 else 0)
        }
        return helper.writableDatabase.update(
            AutoStopDatabaseHelper.TABLE_TASKS,
            values,
            "${AutoStopDatabaseHelper.COLUMN_TASK_ID}=?",
            arrayOf(taskId.toString())
        )
    }

    private fun taskToValues(task: StopTask): ContentValues = ContentValues().apply {
        put(AutoStopDatabaseHelper.COLUMN_PACKAGE_NAME, task.packageName)
        put(AutoStopDatabaseHelper.COLUMN_APP_NAME, task.appName)
        put(AutoStopDatabaseHelper.COLUMN_DURATION_MINUTES, task.durationMinutes)
        put(AutoStopDatabaseHelper.COLUMN_TRIGGER_AT_MILLIS, task.triggerAtMillis)
        put(AutoStopDatabaseHelper.COLUMN_CREATED_AT_MILLIS, task.createdAtMillis)
        put(AutoStopDatabaseHelper.COLUMN_STATUS, task.status.name)
        put(AutoStopDatabaseHelper.COLUMN_ACTION_FORCE_STOP, if (task.actionForceStop) 1 else 0)
        put(AutoStopDatabaseHelper.COLUMN_ACTION_NOTIFY, if (task.actionNotify) 1 else 0)
        put(AutoStopDatabaseHelper.COLUMN_EXECUTOR_TYPE, task.executorType.name)
        put(AutoStopDatabaseHelper.COLUMN_LAST_ERROR, task.lastError)
        put(AutoStopDatabaseHelper.COLUMN_RECOVERED_AFTER_BOOT, if (task.isRecoveredAfterBoot) 1 else 0)
    }

    private fun activeStatusArgs(): Array<String> = arrayOf(
        TaskStatus.PENDING.name,
        TaskStatus.RUNNING.name
    )

    private fun buildListFromCursor(cursor: Cursor): List<StopTask> {
        val tasks = mutableListOf<StopTask>()
        while (cursor.moveToNext()) {
            runCatching { cursorToTask(cursor) }.onSuccess { task ->
                tasks += task
            }
        }
        return tasks
    }

    private fun cursorToTask(cursor: Cursor): StopTask = StopTask(
        id = cursor.getLong(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_TASK_ID)),
        packageName = cursor.getString(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_PACKAGE_NAME)),
        appName = cursor.getString(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_APP_NAME)),
        durationMinutes = cursor.getInt(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_DURATION_MINUTES)),
        triggerAtMillis = cursor.getLong(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_TRIGGER_AT_MILLIS)),
        createdAtMillis = cursor.getLong(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_CREATED_AT_MILLIS)),
        status = cursor.getEnumOrDefault(
            AutoStopDatabaseHelper.COLUMN_STATUS,
            TaskStatus.FAILED
        ),
        actionForceStop = cursor.getInt(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_ACTION_FORCE_STOP)) != 0,
        actionNotify = cursor.getInt(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_ACTION_NOTIFY)) != 0,
        executorType = cursor.getEnumOrDefault(
            AutoStopDatabaseHelper.COLUMN_EXECUTOR_TYPE,
            ExecutorType.NONE
        ),
        lastError = cursor.getString(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LAST_ERROR)),
        isRecoveredAfterBoot = cursor.getInt(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_RECOVERED_AFTER_BOOT)) != 0
    )

    private inline fun <reified T : Enum<T>> Cursor.getEnumOrDefault(
        columnName: String,
        defaultValue: T
    ): T {
        val value = getString(getColumnIndexOrThrow(columnName)) ?: return defaultValue
        return enumValues<T>().firstOrNull { it.name == value } ?: defaultValue
    }
}
