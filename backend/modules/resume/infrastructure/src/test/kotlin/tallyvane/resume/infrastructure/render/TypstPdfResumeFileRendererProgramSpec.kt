package tallyvane.resume.infrastructure.render

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.platform.exec.factory.ExternalProcessRunnerFactory
import tallyvane.resume.application.model.file.ResumeFileReadabilityOutcome
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts
import java.nio.file.Path
import kotlin.uuid.Uuid

private const val TYPST_PROGRAM_VARIABLE = "TALLYVANE_TYPST_PROGRAM"

/**
 * Runs the real Typst compiler on each template and reads the PDF back.
 *
 * The specs are registered only when [TYPST_PROGRAM_VARIABLE] names a program; without it this class runs no test,
 * because the compiler is not part of every build.
 */
class TypstPdfResumeFileRendererProgramSpec : StringSpec() {
    init {
        val program = System.getenv(TYPST_PROGRAM_VARIABLE)?.takeIf { it.isNotBlank() }
        if (program != null) {
            ResumeTemplate.entries.forEach { template ->
                "renders the ${template.key} template and the lines can be read back from the PDF" {
                    val document = sampleDocument(template)
                    val renderer = TypstPdfResumeFileRenderer(ExternalProcessRunnerFactory().jvm(), Path.of(program))

                    val outcome = renderer.render(document)

                    val rendered = outcome.shouldBeInstanceOf<ResumeFileRenderingOutcome.Rendered>()
                    rendered.pageCount shouldBe 1
                    PdfBoxResumeFileReadabilityVerifier().verify(rendered.bytes, document.lines())
                        .shouldBeInstanceOf<ResumeFileReadabilityOutcome.Readable>()
                }
            }
        }
    }

    private fun sampleDocument(template: ResumeTemplate): ResumeDocument = ResumeDocument(
        ResumeHeaderContacts(
            "Ada Lovelace",
            "ada@example.com",
            "+44 20 7946 0000",
            "London",
            null,
            "github.com/ada",
            null,
        ),
        "Senior Developer",
        listOf("Kotlin", "SQL"),
        listOf(
            ResumeSection(
                sampleSection,
                null,
                "Globex",
                "2021-03 - 2023-06",
                listOf(
                    sampleLine(1, "Built the billing service with \"quotes\" and #hash"),
                    sampleLine(2, "Cut query time by 40 percent"),
                ),
            ),
        ),
        template,
    )

    private fun sampleLine(number: Int, text: String): ResumeLine = ResumeLine(
        Uuid.parse("00000000-0000-7000-8000-%012d".format(number)),
        text,
        listOf(sampleFact),
        ResumeLineWritingStyle.Verbatim,
    )

    private companion object {
        val sampleSection: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
        val sampleFact: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
    }
}
