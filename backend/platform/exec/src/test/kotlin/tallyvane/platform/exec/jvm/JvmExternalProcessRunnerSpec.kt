package tallyvane.platform.exec.jvm

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.platform.exec.ExternalProcessCommand
import tallyvane.platform.exec.ExternalProcessOutcome
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val LARGE_LIMIT = 1_000_000

/**
 * A tiny program run through the JVM source launcher, so the tests need no compiled helper.
 *
 * Its mode is the first argument: `echo` prints the rest joined by `|`, `fail` prints to standard
 * error and exits with 3, `sleep` records its process id in a file and waits a minute, and `flood`
 * prints without end.
 */
private const val PROBE_SOURCE = """
public class Probe {
    public static void main(String[] args) throws Exception {
        switch (args[0]) {
            case "echo" -> System.out.print(String.join("|", java.util.Arrays.copyOfRange(args, 1, args.length)));
            case "fail" -> { System.err.print("oops"); System.exit(3); }
            case "sleep" -> {
                java.nio.file.Files.writeString(java.nio.file.Path.of(args[1]), String.valueOf(ProcessHandle.current().pid()));
                Thread.sleep(60_000);
            }
            case "flood" -> { while (true) System.out.print("0123456789"); }
            default -> throw new IllegalArgumentException(args[0]);
        }
    }
}
"""

class JvmExternalProcessRunnerSpec :
    StringSpec({
        val runner = JvmExternalProcessRunner()
        val javaExecutable = if (System.getProperty("os.name").startsWith("Windows")) "java.exe" else "java"
        val java: Path = Path.of(System.getProperty("java.home"), "bin", javaExecutable)
        val withTemporaryFolder: suspend (suspend (Path) -> Unit) -> Unit = { block ->
            val root = Files.createTempDirectory("external-process-spec")
            try {
                block(root)
            } finally {
                root.toFile().deleteRecursively()
            }
        }
        val commandIn: (Path, List<String>, Duration, Int) -> ExternalProcessCommand =
            { folder, arguments, timeout, maximumOutputBytes ->
                ExternalProcessCommand(
                    program = java,
                    arguments = listOf(folder.resolve("Probe.java").toString()) + arguments,
                    workingDirectory = folder,
                    timeout = timeout,
                    maximumOutputBytes = maximumOutputBytes,
                )
            }

        "returns the exit code and the output of a finished program" {
            withTemporaryFolder { folder ->
                Files.writeString(folder.resolve("Probe.java"), PROBE_SOURCE)

                val outcome = runner.run(commandIn(folder, listOf("echo", "hello"), 60.seconds, LARGE_LIMIT))

                outcome shouldBe ExternalProcessOutcome.Completed(0, "hello")
            }
        }

        "reports a non-zero exit code and folds standard error into the output" {
            withTemporaryFolder { folder ->
                Files.writeString(folder.resolve("Probe.java"), PROBE_SOURCE)

                val outcome = runner.run(commandIn(folder, listOf("fail"), 60.seconds, LARGE_LIMIT))

                outcome shouldBe ExternalProcessOutcome.Completed(3, "oops")
            }
        }

        "kills a program that runs past its timeout" {
            withTemporaryFolder { folder ->
                Files.writeString(folder.resolve("Probe.java"), PROBE_SOURCE)
                val pidFile = folder.resolve("pid.txt")

                val sleeping = commandIn(folder, listOf("sleep", pidFile.toString()), 15.seconds, LARGE_LIMIT)

                val outcome = runner.run(sleeping)

                outcome.shouldBeInstanceOf<ExternalProcessOutcome.TimedOut>()
                val pid = Files.readString(pidFile).trim().toLong()
                ProcessHandle.of(pid).ifPresent { it.onExit().get(30, TimeUnit.SECONDS) }
                ProcessHandle.of(pid).map { it.isAlive }.orElse(false) shouldBe false
            }
        }

        "stops a program whose output goes past the limit" {
            withTemporaryFolder { folder ->
                Files.writeString(folder.resolve("Probe.java"), PROBE_SOURCE)

                val outcome = runner.run(commandIn(folder, listOf("flood"), 60.seconds, 1_000))

                outcome.shouldBeInstanceOf<ExternalProcessOutcome.OutputTooLarge>()
            }
        }

        "reports a program that does not exist as not started" {
            withTemporaryFolder { folder ->
                val missing = ExternalProcessCommand(
                    program = folder.resolve("no-such-program"),
                    arguments = emptyList(),
                    workingDirectory = folder,
                    timeout = 60.seconds,
                    maximumOutputBytes = LARGE_LIMIT,
                )

                val outcome = runner.run(missing)

                outcome.shouldBeInstanceOf<ExternalProcessOutcome.NotStarted>()
            }
        }

        "passes an argument with a space and a semicolon as one argument" {
            withTemporaryFolder { folder ->
                Files.writeString(folder.resolve("Probe.java"), PROBE_SOURCE)

                val outcome = runner.run(commandIn(folder, listOf("echo", "one two; three"), 60.seconds, LARGE_LIMIT))

                outcome shouldBe ExternalProcessOutcome.Completed(0, "one two; three")
            }
        }
    })
