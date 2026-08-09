package com.vexeno.autostoptimer.executor

import com.vexeno.autostoptimer.app.AppDebugLogStore
import com.vexeno.autostoptimer.domain.executor.CommandExecutor
import com.vexeno.autostoptimer.domain.executor.ExecResult
import com.vexeno.autostoptimer.domain.model.ExecutorType

class AdbExecutor(
    private val debugLogStore: AppDebugLogStore,
    private val shellCommandRunner: ShellCommandRunner = ShellCommandRunner()
) : CommandExecutor {
    override val type: ExecutorType = ExecutorType.ADB

    override fun isAvailable(): Boolean {
        val shellUid = isShellUid()
        val available = shellUid
        debugLogStore.append("adb available=$available shellUid=$shellUid")
        return available
    }

    override suspend fun executeForceStop(packageName: String): ExecResult {
        if (!isValidPackageName(packageName)) {
            debugLogStore.append("adb invalid packageName=$packageName")
            return ExecResult(false, "am force-stop", error = "Invalid package name")
        }

        val command = "am force-stop $packageName"
        debugLogStore.append("adb execute command=$command shellUid=${isShellUid()}")
        val result = shellCommandRunner.runShell(command)
        debugLogStore.append(
            "adb result command=$command success=${result.success} exitCode=${result.exitCode} " +
                "timedOut=${result.timedOut} output=${result.output} error=${result.error.orEmpty()}"
        )
        return ExecResult(
            success = result.success,
            command = command,
            output = result.output,
            error = if (result.success) null else result.output.ifBlank { "Shell executor failed: not running as shell UID" }
        )
    }

    private fun isShellUid(): Boolean = shellCommandRunner.runShell("id", 4).output.contains("uid=2000")

    private fun isValidPackageName(packageName: String): Boolean =
        packageName.matches(Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+"))
}
