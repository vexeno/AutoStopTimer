package com.vexeno.autostoptimer.executor

import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

class ShellCommandRunner {
    fun run(command: List<String>, timeoutSeconds: Long = DEFAULT_TIMEOUT_SECONDS): ShellResult {
        return try {
            val process = ProcessBuilder(command).redirectErrorStream(true).start()
            readProcessResult(process, timeoutSeconds, readErrorStream = false)
        } catch (throwable: Throwable) {
            ShellResult(false, throwable.message.orEmpty(), -1, error = throwable.message)
        }
    }

    fun run(process: Process, timeoutSeconds: Long = DEFAULT_TIMEOUT_SECONDS): ShellResult {
        return try {
            readProcessResult(process, timeoutSeconds, readErrorStream = true)
        } catch (throwable: Throwable) {
            ShellResult(false, throwable.message.orEmpty(), -1, error = throwable.message)
        }
    }

    fun runShell(command: String, timeoutSeconds: Long = DEFAULT_TIMEOUT_SECONDS): ShellResult =
        run(listOf("sh", "-c", command), timeoutSeconds)

    private fun readProcessResult(
        process: Process,
        timeoutSeconds: Long,
        readErrorStream: Boolean
    ): ShellResult {
        val executor = Executors.newFixedThreadPool(if (readErrorStream) 3 else 2)
        val outputFuture = executor.submit<String> { readStream(process.inputStream) }
        val errorFuture = if (readErrorStream) {
            executor.submit<String> { readStream(process.errorStream) }
        } else {
            null
        }
        val waitFuture = executor.submit<Int> { process.waitFor() }

        return try {
            val exitCode = waitFuture.get(timeoutSeconds, TimeUnit.SECONDS)
            val output = getStreamResult(outputFuture)
            val errorOutput = errorFuture?.let(::getStreamResult).orEmpty()
            val diagnostic = errorOutput.ifBlank { null }
            ShellResult(
                success = exitCode == 0,
                output = output,
                exitCode = exitCode,
                error = if (exitCode == 0) null else diagnostic ?: "Command exited with code $exitCode"
            )
        } catch (_: TimeoutException) {
            process.destroyForcibly()
            waitFuture.cancel(true)
            val output = getStreamResult(outputFuture)
            val errorOutput = errorFuture?.let(::getStreamResult).orEmpty()
            ShellResult(
                success = false,
                output = output,
                exitCode = -1,
                timedOut = true,
                error = errorOutput.ifBlank { "Command timed out" }
            )
        } catch (throwable: Throwable) {
            process.destroyForcibly()
            val cause = (throwable as? ExecutionException)?.cause ?: throwable
            val output = getStreamResult(outputFuture)
            val errorOutput = errorFuture?.let(::getStreamResult).orEmpty()
            ShellResult(
                success = false,
                output = output,
                exitCode = -1,
                error = listOfNotNull(
                    cause.message?.takeIf { it.isNotBlank() },
                    errorOutput.takeIf { it.isNotBlank() }
                ).joinToString("\n").ifBlank { "Could not confirm command completion" }
            )
        } finally {
            executor.shutdownNow()
        }
    }

    private fun readStream(inputStream: java.io.InputStream): String = inputStream.use {
        BufferedReader(InputStreamReader(it)).readText().trim()
    }

    private fun getStreamResult(future: java.util.concurrent.Future<String>): String = runCatching {
        future.get(STREAM_READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
    }.getOrDefault("")

    data class ShellResult(
        val success: Boolean,
        val output: String,
        val exitCode: Int,
        val timedOut: Boolean = false,
        val error: String? = null
    )

    companion object {
        private const val DEFAULT_TIMEOUT_SECONDS = 12L
        private const val STREAM_READ_TIMEOUT_SECONDS = 1L
    }
}
