package tallyvane.platform.exec.jvm

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withTimeoutOrNull
import tallyvane.platform.exec.ExternalProcessCommand
import tallyvane.platform.exec.ExternalProcessOutcome
import tallyvane.platform.exec.ExternalProcessRunner
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.nio.charset.StandardCharsets

/**
 * Runs a program with [ProcessBuilder], never through a shell, so arguments are not interpreted.
 *
 * The environment is cleared so a program sees only what it is given. Output is read on a background
 * thread up to the limit; a program that exceeds it is killed rather than left blocked on a full pipe.
 * The process and its children are killed whenever the run ends early, for a timeout or a cancelled
 * coroutine, so nothing keeps running after the caller has moved on.
 */
internal class JvmExternalProcessRunner : ExternalProcessRunner {
    override suspend fun run(command: ExternalProcessCommand): ExternalProcessOutcome {
        val process = try {
            start(command)
        } catch (failure: IOException) {
            return ExternalProcessOutcome.NotStarted(failure.message.orEmpty())
        }
        return supervise(process, command)
    }

    private fun start(command: ExternalProcessCommand): Process =
        ProcessBuilder(listOf(command.program.toString()) + command.arguments)
            .directory(command.workingDirectory.toFile())
            .redirectErrorStream(true)
            .apply { environment().clear() }
            .start()

    /**
     * Waits for the program within the time limit while its output is read in parallel.
     *
     * The kill sits in a `finally` inside the scope rather than after it: the reader is blocked on the
     * pipe until the process dies, so a kill placed after the scope would wait for a reader that waits
     * for the kill.
     */
    private suspend fun supervise(process: Process, command: ExternalProcessCommand): ExternalProcessOutcome =
        coroutineScope {
            val output = async(Dispatchers.IO) { readBounded(process, command.maximumOutputBytes) }
            try {
                withTimeoutOrNull(command.timeout) {
                    val exitCode = runInterruptible(Dispatchers.IO) { process.waitFor() }
                    val bytes = output.await()
                    if (bytes == null) {
                        ExternalProcessOutcome.OutputTooLarge()
                    } else {
                        ExternalProcessOutcome.Completed(exitCode, bytes.toString(StandardCharsets.UTF_8))
                    }
                } ?: ExternalProcessOutcome.TimedOut()
            } finally {
                destroyTree(process)
            }
        }

    /**
     * Reads the program's output up to [limit] bytes. Returns `null` and kills the program if it goes past.
     */
    private fun readBounded(process: Process, limit: Int): ByteArray? {
        val collected = ByteArrayOutputStream()
        val finished = copyUpTo(process, collected, limit)
        if (!finished) destroyTree(process)
        return if (finished) collected.toByteArray() else null
    }

    /**
     * Copies the output into [collected] until its end, and returns `false` as soon as the limit would be passed.
     *
     * A read that fails because the process was killed is the normal end of a stopped run, so it counts as
     * the end of the output; the exit code, not the output, is what the caller then acts on.
     */
    private fun copyUpTo(process: Process, collected: ByteArrayOutputStream, limit: Int): Boolean {
        val buffer = ByteArray(BUFFER_BYTES)
        return try {
            process.inputStream.use { input ->
                var read = input.read(buffer)
                while (read >= 0 && collected.size() + read <= limit) {
                    collected.write(buffer, 0, read)
                    read = input.read(buffer)
                }
                read < 0
            }
        } catch (ignoredAfterKill: IOException) {
            true
        }
    }

    /**
     * Kills the children first: once the parent is gone its children are re-parented and can no longer be found.
     */
    private fun destroyTree(process: Process) {
        process.descendants().forEach { it.destroyForcibly() }
        process.destroyForcibly()
    }

    private companion object {
        const val BUFFER_BYTES = 8192
    }
}
