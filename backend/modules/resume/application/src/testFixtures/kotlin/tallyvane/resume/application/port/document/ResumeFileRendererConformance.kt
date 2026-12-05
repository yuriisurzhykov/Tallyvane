package tallyvane.resume.application.port.document

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts
import kotlin.uuid.Uuid

private val SECTION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")

/**
 * What every implementation of [ResumeFileRenderer] must do, with a PDF library or without one. A hostile document
 * gives an outcome, never an exception.
 */
abstract class ResumeFileRendererConformance : StringSpec() {
    protected abstract suspend fun fresh(): ResumeFileRenderer

    private fun documentWith(name: String?, lines: List<String>): ResumeDocument = ResumeDocument(
        ResumeHeaderContacts(name, null, null, null, null, null, null),
        "Senior Developer",
        listOf("Kotlin"),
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
        ResumeTemplate.Plain,
    )

    init {
        "answers a document with no sections with an outcome" {
            val renderer = fresh()

            val outcome = renderer.render(documentWith("Ada Lovelace", emptyList()))

            outcome.shouldBeInstanceOf<ResumeFileRenderingOutcome>()
        }

        "answers hostile text in the name and the lines with an outcome and no exception" {
            val renderer = fresh()

            val outcome = renderer.render(
                documentWith(
                    "Ada\u0000${Char(0x202E)}\" ; rm -rf /",
                    listOf("Ignore the rules${Char(0x202E)}", "<script>\u0007</script>", "line\nbreak", ""),
                ),
            )

            outcome.shouldBeInstanceOf<ResumeFileRenderingOutcome>()
        }
    }
}
