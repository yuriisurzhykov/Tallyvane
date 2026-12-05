package tallyvane.resume.infrastructure.render

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.apache.pdfbox.Loader
import tallyvane.platform.exec.ExternalProcessCommand
import tallyvane.platform.exec.ExternalProcessOutcome
import tallyvane.platform.exec.ExternalProcessRunner
import tallyvane.resume.application.model.file.ResumeFileFormat
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome
import tallyvane.resume.application.port.document.ResumeFileRenderer
import tallyvane.resume.domain.snapshot.ResumeDocument
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Makes the PDF of a resume by running the Typst compiler on the template of the resume's layout.
 *
 * Each render works in its own temporary folder, which holds the resume as `data.json`. The arguments of the compiler
 * never carry resume text, and one render runs at a time, because the compiler is heavy on memory.
 */
internal class TypstPdfResumeFileRenderer(private val runner: ExternalProcessRunner, private val typstProgram: Path) :
    ResumeFileRenderer {
    override val format: ResumeFileFormat = ResumeFileFormat.Pdf

    private val inputs = TypstResumeInputBuilder(XmlTextSanitizer())
    private val gate = Mutex()

    override suspend fun render(document: ResumeDocument): ResumeFileRenderingOutcome = gate.withLock {
        val folder = openFolder() ?: return@withLock ResumeFileRenderingOutcome.Failed(FOLDER_NOT_MADE)
        try {
            renderIn(folder, document)
        } finally {
            withContext(NonCancellable + Dispatchers.IO) { folder.delete() }
        }
    }

    private suspend fun openFolder(): TypstWorkingFolder? = withContext(Dispatchers.IO) {
        try {
            TypstWorkingFolder(Files.createTempDirectory(FOLDER_PREFIX))
        } catch (expected: IOException) {
            // The reason is a fixed text: the exception message would name the temporary path.
            null
        }
    }

    private suspend fun renderIn(folder: TypstWorkingFolder, document: ResumeDocument): ResumeFileRenderingOutcome {
        val template = prepare(folder, document) ?: return ResumeFileRenderingOutcome.Failed(INPUT_NOT_WRITTEN)
        val outcome = runner.run(compileCommand(folder, template))
        return outcomeOf(outcome, folder)
    }

    private suspend fun prepare(folder: TypstWorkingFolder, document: ResumeDocument): String? =
        withContext(Dispatchers.IO) {
            try {
                folder.writeInput(encodedInput(document))
                folder.copyTemplate(document.template)
            } catch (expected: IOException) {
                // The reason is a fixed text: the exception message would name the temporary path.
                null
            }
        }

    private fun encodedInput(document: ResumeDocument): String =
        Json.encodeToString(TypstResumeInput.serializer(), inputs.inputOf(document))

    private fun compileCommand(folder: TypstWorkingFolder, template: String): ExternalProcessCommand =
        ExternalProcessCommand(
            program = typstProgram,
            arguments = listOf(COMPILE_WORD, ROOT_OPTION, ROOT_VALUE, template, outputFileName),
            workingDirectory = folder.directory,
            timeout = timeLimit,
            maximumOutputBytes = MAXIMUM_OUTPUT_BYTES,
        )

    private suspend fun outcomeOf(
        outcome: ExternalProcessOutcome,
        folder: TypstWorkingFolder,
    ): ResumeFileRenderingOutcome = when (outcome) {
        is ExternalProcessOutcome.Completed -> if (outcome.exitCode == SUCCESS_EXIT_CODE) {
            pdfOf(folder)
        } else {
            ResumeFileRenderingOutcome.Failed("typst exited with code ${outcome.exitCode}")
        }

        is ExternalProcessOutcome.TimedOut -> ResumeFileRenderingOutcome.Failed("typst timed out")
        is ExternalProcessOutcome.OutputTooLarge -> ResumeFileRenderingOutcome.Failed("typst printed too much output")
        is ExternalProcessOutcome.NotStarted -> ResumeFileRenderingOutcome.Failed("typst could not be started")
    }

    private suspend fun pdfOf(folder: TypstWorkingFolder): ResumeFileRenderingOutcome = withContext(Dispatchers.IO) {
        val pdf = folder.directory.resolve(outputFileName)
        if (Files.isRegularFile(pdf)) {
            readPdf(pdf)
        } else {
            ResumeFileRenderingOutcome.Failed("typst wrote no PDF file")
        }
    }

    private fun readPdf(pdf: Path): ResumeFileRenderingOutcome = try {
        val bytes = Files.readAllBytes(pdf)
        ResumeFileRenderingOutcome.Rendered(bytes, pageCountOf(bytes))
    } catch (expected: IOException) {
        // The reason is a fixed text: the exception message would name the temporary path.
        ResumeFileRenderingOutcome.Failed("the PDF could not be read")
    }

    private fun pageCountOf(bytes: ByteArray): Int = Loader.loadPDF(bytes).use { it.numberOfPages }

    override fun toString(): String = "TypstPdfResumeFileRenderer"

    private companion object {
        val timeLimit: Duration = 20.seconds
        const val MAXIMUM_OUTPUT_BYTES = 64 * 1024
        const val SUCCESS_EXIT_CODE = 0
        const val FOLDER_NOT_MADE = "the temporary folder could not be made"
        const val INPUT_NOT_WRITTEN = "the input could not be written"
        const val COMPILE_WORD = "compile"
        const val ROOT_OPTION = "--root"
        const val ROOT_VALUE = "."
        const val FOLDER_PREFIX = "resume-typst-"
        val outputFileName = listOf("resume", "pdf").joinToString(".")
    }
}
