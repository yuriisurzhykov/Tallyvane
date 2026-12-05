package tallyvane.resume.infrastructure.render

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tallyvane.platform.exec.ExternalProcessOutcome
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome
import tallyvane.resume.application.port.document.ResumeFileRenderer
import tallyvane.resume.application.port.document.ResumeFileRendererConformance
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts
import java.nio.file.Files
import java.nio.file.Path
import kotlin.uuid.Uuid

private val PROGRAM: Path = Path.of("typst-under-test")
private val SECTION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private const val HOSTILE_NAME = "Ada \"Quoted\" #eval(\"1\") \\ back"
private const val HOSTILE_LINE = "Line one\nline two #let x = 1"
private const val HOSTILE_LINE_FLAT = "Line one line two #let x = 1"

/**
 * Checks the Typst renderer with a stand-in runner: what is run, what the input holds, that the folder is removed,
 * that every runner outcome gives a failure, and that one render runs at a time.
 */
class TypstPdfResumeFileRendererSpec : ResumeFileRendererConformance() {
    override suspend fun fresh(): ResumeFileRenderer = TypstPdfResumeFileRenderer(TypstRunnerFake(), PROGRAM)

    init {
        "runs the compiler on the template of the layout with a fixed argument list" {
            val runner = TypstRunnerFake()

            val document = documentWith("Ada", listOf("Built it"), ResumeTemplate.Accent)

            TypstPdfResumeFileRenderer(runner, PROGRAM).render(document)

            val command = runner.ran.single()
            command.program shouldBe PROGRAM
            command.arguments shouldBe listOf(
                "compile",
                "--root",
                ".",
                TypstRunnerFake.dotted("accent", "typ"),
                TypstRunnerFake.dotted("resume", "pdf"),
            )
        }

        "keeps hostile resume text out of the arguments" {
            val runner = TypstRunnerFake()

            TypstPdfResumeFileRenderer(runner, PROGRAM).render(documentWith(HOSTILE_NAME, listOf(HOSTILE_LINE)))

            runner.ran.single().arguments.forEach { it shouldNotContain "eval" }
        }

        "writes the resume into data.json as values, and the template holds no resume text" {
            var input = ""
            var template = ""
            val runner = TypstRunnerFake { command ->
                input = command.workingDirectory.resolve(TypstRunnerFake.dotted("data", "json")).toFile().readText()
                template = command.workingDirectory.resolve(TypstRunnerFake.dotted("plain", "typ")).toFile().readText()
                TypstRunnerFake.completedWithPdf(command)
            }

            TypstPdfResumeFileRenderer(runner, PROGRAM).render(documentWith(HOSTILE_NAME, listOf(HOSTILE_LINE)))

            val json = Json.parseToJsonElement(input).jsonObject
            json.getValue("name").jsonPrimitive.content shouldBe HOSTILE_NAME
            json.getValue("skillLine").jsonPrimitive.content shouldBe "Kotlin, SQL"
            val section = json.getValue("sections").jsonArray.single().jsonObject
            section.getValue("lines").jsonArray.map { it.jsonPrimitive.content } shouldBe listOf(HOSTILE_LINE_FLAT)
            template shouldNotContain "eval"
        }

        "deletes the working folder after a successful run" {
            val runner = TypstRunnerFake()

            TypstPdfResumeFileRenderer(runner, PROGRAM).render(documentWith("Ada", listOf("Built it")))

            Files.exists(runner.ran.single().workingDirectory) shouldBe false
        }

        "deletes the working folder after a failed run" {
            val runner = TypstRunnerFake { ExternalProcessOutcome.TimedOut() }

            val outcome = TypstPdfResumeFileRenderer(runner, PROGRAM).render(documentWith("Ada", listOf("Built it")))

            outcome.shouldBeInstanceOf<ResumeFileRenderingOutcome.Failed>().reason shouldBe "typst timed out"
            Files.exists(runner.ran.single().workingDirectory) shouldBe false
        }

        "answers a completed run with the PDF and its page count" {
            val runner = TypstRunnerFake { command ->
                command.workingDirectory.resolve(command.arguments.last())
                    .toFile()
                    .writeBytes(TypstRunnerFake.pdfWithPages(2))
                ExternalProcessOutcome.Completed(0, "")
            }

            val outcome = TypstPdfResumeFileRenderer(runner, PROGRAM).render(documentWith("Ada", listOf("Built it")))

            val rendered = outcome.shouldBeInstanceOf<ResumeFileRenderingOutcome.Rendered>()
            rendered.pageCount shouldBe 2
            String(rendered.bytes, 0, PDF_HEADER_LENGTH, Charsets.US_ASCII) shouldBe "%PDF"
        }

        "answers each runner outcome that is not a PDF with a failure that keeps the output out" {
            val outcomes = listOf(
                ExternalProcessOutcome.Completed(1, "SECRET OUTPUT"),
                ExternalProcessOutcome.Completed(0, "SECRET OUTPUT"),
                ExternalProcessOutcome.TimedOut(),
                ExternalProcessOutcome.OutputTooLarge(),
                ExternalProcessOutcome.NotStarted("C:/secret/path"),
            )

            outcomes.forEach { outcome ->
                val runner = TypstRunnerFake { outcome }

                val result = TypstPdfResumeFileRenderer(runner, PROGRAM)
                    .render(documentWith("Ada", listOf("Built it")))

                val failed = result.shouldBeInstanceOf<ResumeFileRenderingOutcome.Failed>()
                failed.reason shouldNotContain "SECRET"
                failed.reason shouldNotContain "secret"
            }
        }

        "runs one render at a time" {
            val runner = TypstRunnerFake()
            val renderer = TypstPdfResumeFileRenderer(runner, PROGRAM)
            val document = documentWith("Ada", listOf("Built it"))

            coroutineScope {
                listOf(
                    async(Dispatchers.Default) { renderer.render(document) },
                    async(Dispatchers.Default) { renderer.render(document) },
                ).awaitAll()
            }

            runner.ran.size shouldBe 2
            runner.peakConcurrency shouldBe 1
        }
    }

    private fun documentWith(
        name: String?,
        lines: List<String>,
        template: ResumeTemplate = ResumeTemplate.Plain,
    ): ResumeDocument = ResumeDocument(
        ResumeHeaderContacts(name, "ada@example.com", null, "London", null, null, null),
        "Senior Developer",
        listOf("Kotlin", "SQL"),
        listOf(
            ResumeSection(
                SECTION,
                null,
                "Globex",
                "2021-03 - 2023-06",
                lines.mapIndexed { index, text ->
                    ResumeLine(
                        Uuid.parse("00000000-0000-7000-8000-%012d".format(index + 1)),
                        text,
                        listOf(FACT),
                        ResumeLineWritingStyle.Verbatim,
                    )
                },
            ),
        ),
        template,
    )

    private companion object {
        const val PDF_HEADER_LENGTH = 4
    }
}
