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
        val logs = mutableListOf<ExecutionLog>()
        while (cursor.moveToNext()) {
            logs += ExecutionLog(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_ID)),
                taskId = if (cursor.isNull(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_TASK_ID))) {
                    null
                } else {
                    cursor.getLong(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_TASK_ID))
                },
                timeMillis = cursor.getLong(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_TIME_MILLIS)),
                executorType = cursor.getEnumOrDefault(
                    AutoStopDatabaseHelper.COLUMN_LOG_EXECUTOR_TYPE,
                    ExecutorType.NONE
                ),
                command = cursor.getString(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_COMMAND)),
                result = cursor.getString(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_RESULT)),
                success = cursor.getInt(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_SUCCESS)) != 0,
                errorMessage = cursor.getString(cursor.getColumnIndexOrThrow(AutoStopDatabaseHelper.COLUMN_LOG_ERROR_MESSAGE))
            )
        }
        logs
    }

    private inline fun <reified T : Enum<T>> android.database.Cursor.getEnumOrDefault(
        columnName: String,
        defaultValue: T
    ): T {
        val value = getString(getColumnIndexOrThrow(columnName)) ?: return defaultValue
        return enumValues<T>().firstOrNull { it.name == value } ?: defaultValue
    }
}
