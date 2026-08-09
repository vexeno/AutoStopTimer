package com.vexeno.autostoptimer.executor

import com.vexeno.autostoptimer.domain.executor.CommandExecutor
import com.vexeno.autostoptimer.domain.executor.ExecResult
import com.vexeno.autostoptimer.domain.model.ExecutorType

class RootExecutor(
    private val shellCommandRunner: ShellCommandRunner = ShellCommandRunner()
) : CommandExecutor {
    override val type: ExecutorType = ExecutorType.ROOT

    override fun isAvailable(): Boolean = shellCommandRunner.run(listOf("su", "-c", "id"), 6).success

    override suspend fun executeForceStop(packageName: String): ExecResult {
        if (!isValidPackageName(packageName)) {
            return ExecResult(false, "su -c am force-stop", error = "Invalid package name")
        }

        val command = "su -c am force-stop $packageName"
        val result = shellCommandRunner.run(listOf("su", "-c", "am force-stop $packageName"))
        return ExecResult(
            success = result.success,
            command = command,
            output = result.output,
            error = if (result.success) null else result.output.ifBlank { "Root executor failed" }
        )
    }

    private fun isValidPackageName(packageName: String): Boolean =
        packageName.matches(Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+"))
}
