package com.vexeno.autostoptimer.data.repository

import android.content.ContentValues
import android.content.Context
import com.vexeno.autostoptimer.data.local.AutoStopDatabaseHelper
import com.vexeno.autostoptimer.domain.model.ExecutionLog
import com.vexeno.autostoptimer.domain.model.ExecutorType

class SQLiteExecutionLogRepository(context: Context) : ExecutionLogRepository {
    private val helper = AutoStopDatabaseHelper(context.applicationContext)

    override fun insert(log: ExecutionLog): Long {
        val values = ContentValues().apply {
            put(AutoStopDatabaseHelper.COLUMN_LOG_TASK_ID, log.taskId)
            put(AutoStopDatabaseHelper.COLUMN_LOG_TIME_MILLIS, log.timeMillis)
            put(AutoStopDatabaseHelper.COLUMN_LOG_EXECUTOR_TYPE, log.executorType.name)
            put(AutoStopDatabaseHelper.COLUMN_LOG_COMMAND, log.command)
            put(AutoStopDatabaseHelper.COLUMN_LOG_RESULT, log.result)
            put(AutoStopDatabaseHelper.COLUMN_LOG_SUCCESS, if (log.success) 1 else 0)
            put(AutoStopDatabaseHelper.COLUMN_LOG_ERROR_MESSAGE, log.errorMessage)
        }
        return helper.writableDatabase.insert(AutoStopDatabaseHelper.TABLE_EXECUTION_LOGS, null, values)
    }

    override fun getRecent(limit: Int): List<ExecutionLog> = helper.readableDatabase.query(
        AutoStopDatabaseHelper.TABLE_EXECUTION_LOGS,
        null,
        null,
        null,
        null,
        null,
        "${AutoStopDatabaseHelper.COLUMN_LOG_TIME_MILLIS} DESC",
        limit.toString()
    ).use { cursor ->
        val indexId = cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_ID)
        val indexTaskId = cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_TASK_ID)
        val indexTime = cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_TIME_MILLIS)
        val indexExecutor = cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_EXECUTOR_TYPE)
        val indexCommand = cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_COMMAND)
        val indexResult = cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_RESULT)
        val indexSuccess = cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_SUCCESS)
        val indexError = cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_ERROR_MESSAGE)
        val logs = mutableListOf<ExecutionLog>()
        while (cursor.moveToNext()) {
            logs += ExecutionLog(
                id = cursor.getLong(indexId),
                taskId = if (cursor.isNull(indexTaskId)) null else cursor.getLong(indexTaskId),
                timeMillis = cursor.getLong(indexTime),
                executorType = cursor.enumOrDefault(
                    cursor.getString(indexExecutor),
                    ExecutorType.NONE
                ),
                command = cursor.getString(indexCommand),
                result = cursor.getString(indexResult),
                success = cursor.getInt(indexSuccess) != 0,
                errorMessage = cursor.getString(indexError)
            )
        }
        logs
    }

    private inline fun <reified T : Enum<T>> android.database.Cursor.enumOrDefault(
        value: String?,
        defaultValue: T
    ): T {
        if (value == null) return defaultValue
        return enumValues<T>().firstOrNull { it.name == value } ?: defaultValue
    }
}
