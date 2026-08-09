package com.vexeno.autostoptimer.executor

import com.vexeno.autostoptimer.app.AppDebugLogStore
import com.vexeno.autostoptimer.domain.executor.CommandExecutor
import com.vexeno.autostoptimer.domain.executor.ExecResult
import com.vexeno.autostoptimer.domain.model.ExecutorType
import rikka.shizuku.Shizuku
import java.lang.reflect.Method

class ShizukuExecutor(
    private val debugLogStore: AppDebugLogStore
) : CommandExecutor {
    override val type: ExecutorType = ExecutorType.SHIZUKU

    override fun isAvailable(): Boolean {
        val available = Shizuku.pingBinder() && !Shizuku.isPreV11() && Shizuku.checkSelfPermission() == PERMISSION_GRANTED
        debugLogStore.append("shizuku available=$available ping=${Shizuku.pingBinder()} preV11=${Shizuku.isPreV11()} permission=${Shizuku.checkSelfPermission()}")
        return available
    }

    override suspend fun executeForceStop(packageName: String): ExecResult {
        if (!isValidPackageName(packageName)) {
            debugLogStore.append("shizuku invalid packageName=$packageName")
            return ExecResult(false, "shizuku am force-stop", error = "Invalid package name")
        }
        if (!Shizuku.pingBinder()) {
            debugLogStore.append("shizuku not running packageName=$packageName")
            return ExecResult(false, "shizuku am force-stop $packageName", error = "Shizuku service is not running")
        }
        if (Shizuku.isPreV11()) {
            debugLogStore.append("shizuku version too old packageName=$packageName")
            return ExecResult(false, "shizuku am force-stop $packageName", error = "Shizuku version is too old")
        }
        if (Shizuku.checkSelfPermission() != PERMISSION_GRANTED) {
            debugLogStore.append("shizuku permission missing packageName=$packageName")
            return ExecResult(false, "shizuku am force-stop $packageName", error = "Shizuku permission is not granted")
        }

        val command = "shizuku am force-stop $packageName"
        debugLogStore.append("shizuku execute command=$command")
        val result = runShizukuProcess(arrayOf("sh", "-c", "am force-stop $packageName"))
        debugLogStore.append(
            "shizuku result command=$command success=${result.success} exitCode=${result.exitCode} " +
                "timedOut=${result.timedOut} output=${result.output} error=${result.error.orEmpty()}"
        )
        return ExecResult(
            success = result.success,
            command = command,
            output = result.output,
            error = result.error ?: if (result.success) null else "Shizuku executor failed"
        )
    }

    fun requestPermissionIfNeeded(requestCode: Int): Boolean {
        if (!Shizuku.pingBinder() || Shizuku.isPreV11()) {
            return false
        }
        if (Shizuku.checkSelfPermission() == PERMISSION_GRANTED) {
            return false
        }
        Shizuku.requestPermission(requestCode)
        return true
    }

    fun statusText(): String = when {
        !Shizuku.pingBinder() -> "Shizuku 服务未运行：请安装 Shizuku，并通过无线调试或 Root 启动服务。"
        Shizuku.isPreV11() -> "Shizuku 版本过旧：请升级 Shizuku。"
        Shizuku.checkSelfPermission() == PERMISSION_GRANTED -> "Shizuku 已授权：可执行 am force-stop。"
        Shizuku.shouldShowRequestPermissionRationale() -> "Shizuku 未授权：请在 Shizuku 中允许 AutoStop Timer。"
        else -> "Shizuku 未授权：点击授权按钮后在弹窗中允许。"
    }

    private fun runShizukuProcess(command: Array<String>): ShellCommandRunner.ShellResult {
        return try {
            val method = getNewProcessMethod()
            val process = method.invoke(null, command, null, null) as Process
            ShellCommandRunner().run(process)
        } catch (throwable: Throwable) {
            debugLogStore.appendThrowable("shizuku newProcess failed", throwable)
            ShellCommandRunner.ShellResult(false, throwable.cause?.message ?: throwable.message.orEmpty(), -1)
        }
    }

    private fun getNewProcessMethod(): Method = Shizuku::class.java.getDeclaredMethod(
        "newProcess",
        Array<String>::class.java,
        Array<String>::class.java,
        String::class.java
    ).apply { isAccessible = true }

    private fun isValidPackageName(packageName: String): Boolean =
        packageName.matches(Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+"))

    companion object {
        const val PERMISSION_REQUEST_CODE = 1001
        private const val PERMISSION_GRANTED = 0
    }
}
