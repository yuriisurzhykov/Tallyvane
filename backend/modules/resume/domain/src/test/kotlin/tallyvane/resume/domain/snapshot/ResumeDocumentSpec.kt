package tallyvane.resume.domain.snapshot

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import kotlin.uuid.Uuid

private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")

private val SECTION_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d2")

private fun lineSaying(text: String): ResumeLine =
    ResumeLine(Uuid.parse("00000000-0000-7000-8000-0000000000e1"), text, listOf(FACT), ResumeLineWritingStyle.Verbatim)

private fun documentWith(sections: List<ResumeSection>): ResumeDocument = ResumeDocument(
    ResumeHeaderContacts(null, null, null, null, null, null, null),
    "Engineer",
    listOf("Kotlin"),
    sections,
    ResumeTemplate.Plain,
)

class ResumeDocumentSpec :
    StringSpec(
        {
            "the lines come in the order of the sections, each section's lines in theirs" {
                val first = ResumeSection(SECTION_ID, null, "First", "2021", listOf(lineSaying("A1"), lineSaying("A2")))
                val second = ResumeSection(SECTION_ID, null, "Second", "2023", listOf(lineSaying("B1")))

                documentWith(listOf(first, second)).lines() shouldBe listOf("A1", "A2", "B1")
            }

            "a document with no sections has no lines" {
                documentWith(emptyList()).lines() shouldBe emptyList()
            }
        },
    )
