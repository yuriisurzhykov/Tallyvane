package tallyvane.resume.domain.line

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlin.uuid.Uuid

private val LINE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")

class ResumeLineSpec :
    StringSpec(
        {
            "a line with no fact behind it is refused" {
                shouldThrow<IllegalArgumentException> {
                    ResumeLine(LINE, "Built a service", emptyList(), ResumeLineWritingStyle.Verbatim)
                }
            }

            "lines with the same parts are equal" {
                val first = ResumeLine(LINE, "Built a service", listOf(FACT), ResumeLineWritingStyle.Verbatim)
                val second = ResumeLine(LINE, "Built a service", listOf(FACT), ResumeLineWritingStyle.Verbatim)

                first shouldBe second
            }

            "a writing style is found by the key the API spells" {
                ResumeLineWritingStyle.keyed("edited_by_person") shouldBe ResumeLineWritingStyle.EditedByPerson
                ResumeLineWritingStyle.keyed("written_by_hand") shouldBe null
            }
        },
    )
