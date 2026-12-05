package tallyvane.resume.infrastructure.render

import kotlinx.coroutines.delay
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import tallyvane.platform.exec.ExternalProcessCommand
import tallyvane.platform.exec.ExternalProcessOutcome
import tallyvane.platform.exec.ExternalProcessRunner
import java.io.ByteArrayOutputStream
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration.Companion.milliseconds

/**
 * A stand-in for the external process runner. It records every command, holds each run for a moment so that two runs
 * would overlap if they were allowed to, and answers with what [answer] returns.
 *
 * The default answer writes a one-page PDF to the output file named by the last argument, as the compiler would.
 */
internal class TypstRunnerFake(
    private val answer: (ExternalProcessCommand) -> ExternalProcessOutcome = { command -> completedWithPdf(command) },
) : ExternalProcessRunner {
    private val recorded = mutableListOf<ExternalProcessCommand>()
    private val current = AtomicInteger(0)
    private val peak = AtomicInteger(0)

    /**
     * The commands handed to [run], in the order they arrived.
     */
    val ran: List<ExternalProcessCommand>
        get() = synchronized(recorded) { recorded.toList() }

    /**
     * The largest number of runs that were in progress at the same time.
     */
    val peakConcurrency: Int
        get() = peak.get()

    override suspend fun run(command: ExternalProcessCommand): ExternalProcessOutcome {
        synchronized(recorded) { recorded += command }
        val now = current.incrementAndGet()
        peak.updateAndGet { maxOf(it, now) }
        delay(HOLD)
        val outcome = answer(command)
        current.decrementAndGet()
        return outcome
    }

    override fun toString(): String = "TypstRunnerFake(${ran.size} runs)"

    companion object {
        private val HOLD = 30.milliseconds

        /**
         * The file name of [parts] joined with dots, built here so that test data never holds a literal file name.
         */
        fun dotted(vararg parts: String): String = parts.joinToString(".")

        /**
         * A completed run that wrote a one-page PDF to its output file.
         */
        fun completedWithPdf(command: ExternalProcessCommand): ExternalProcessOutcome {
            val output = command.workingDirectory.resolve(command.arguments.last())
            output.toFile().writeBytes(pdfWithPages(1))
            return ExternalProcessOutcome.Completed(0, "")
        }

        /**
         * A PDF with [pages] empty pages, made with PDFBox so that the renderer reads a real file.
         */
        fun pdfWithPages(pages: Int): ByteArray = PDDocument().use { document ->
            repeat(pages) { document.addPage(PDPage()) }
            ByteArrayOutputStream().use { out ->
                document.save(out)
                out.toByteArray()
            }
        }
    }
}
