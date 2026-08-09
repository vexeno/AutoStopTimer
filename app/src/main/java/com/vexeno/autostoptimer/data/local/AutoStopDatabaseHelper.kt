package com.vexeno.autostoptimer.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AutoStopDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_TASKS (
                $COLUMN_TASK_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_PACKAGE_NAME TEXT NOT NULL,
                $COLUMN_APP_NAME TEXT NOT NULL,
                $COLUMN_DURATION_MINUTES INTEGER NOT NULL,
                $COLUMN_TRIGGER_AT_MILLIS INTEGER NOT NULL,
                $COLUMN_CREATED_AT_MILLIS INTEGER NOT NULL,
                $COLUMN_STATUS TEXT NOT NULL,
                $COLUMN_ACTION_FORCE_STOP INTEGER NOT NULL,
                $COLUMN_ACTION_NOTIFY INTEGER NOT NULL,
                $COLUMN_EXECUTOR_TYPE TEXT NOT NULL,
                $COLUMN_LAST_ERROR TEXT,
                $COLUMN_RECOVERED_AFTER_BOOT INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABLE_EXECUTION_LOGS (
                $COLUMN_LOG_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_LOG_TASK_ID INTEGER,
                $COLUMN_LOG_TIME_MILLIS INTEGER NOT NULL,
                $COLUMN_LOG_EXECUTOR_TYPE TEXT NOT NULL,
                $COLUMN_LOG_COMMAND TEXT NOT NULL,
                $COLUMN_LOG_RESULT TEXT NOT NULL,
                $COLUMN_LOG_SUCCESS INTEGER NOT NULL,
                $COLUMN_LOG_ERROR_MESSAGE TEXT
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_tasks_status ON $TABLE_TASKS($COLUMN_STATUS)")
        db.execSQL("CREATE INDEX idx_tasks_trigger_at ON $TABLE_TASKS($COLUMN_TRIGGER_AT_MILLIS)")
        db.execSQL("CREATE INDEX idx_logs_time ON $TABLE_EXECUTION_LOGS($COLUMN_LOG_TIME_MILLIS)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXECUTION_LOGS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        onCreate(db)
    }

    companion object {
        private const val DATABASE_NAME = "autostop_timer.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_TASKS = "stop_tasks"
        const val COLUMN_TASK_ID = "id"
        const val COLUMN_PACKAGE_NAME = "package_name"
        const val COLUMN_APP_NAME = "app_name"
        const val COLUMN_DURATION_MINUTES = "duration_minutes"
        const val COLUMN_TRIGGER_AT_MILLIS = "trigger_at_millis"
        const val COLUMN_CREATED_AT_MILLIS = "created_at_millis"
        const val COLUMN_STATUS = "status"
        const val COLUMN_ACTION_FORCE_STOP = "action_force_stop"
        const val COLUMN_ACTION_NOTIFY = "action_notify"
        const val COLUMN_EXECUTOR_TYPE = "executor_type"
        const val COLUMN_LAST_ERROR = "last_error"
        const val COLUMN_RECOVERED_AFTER_BOOT = "recovered_after_boot"

        const val TABLE_EXECUTION_LOGS = "execution_logs"
        const val COLUMN_LOG_ID = "id"
        const val COLUMN_LOG_TASK_ID = "task_id"
        const val COLUMN_LOG_TIME_MILLIS = "time_millis"
        const val COLUMN_LOG_EXECUTOR_TYPE = "executor_type"
        const val COLUMN_LOG_COMMAND = "command"
        const val COLUMN_LOG_RESULT = "result"
        const val COLUMN_LOG_SUCCESS = "success"
        const val COLUMN_LOG_ERROR_MESSAGE = "error_message"
    }
}
