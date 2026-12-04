package tallyvane.resume.domain.line

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val SAID_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")

private fun factSaying(text: String): ResumeSourceFact =
    ResumeSourceFact(FACT, null, "result", text, "quote", emptyList(), emptyList(), SAID_AT)

class TemplatedResumeLinePolicySpec :
    StringSpec(
        {
            "the English text gets a capital first letter and loses its full stop" {
                TemplatedResumeLinePolicy().compose(factSaying("  cut the cost by 30 percent. ")) shouldBe
                    "Cut the cost by 30 percent"
            }

            "a text with no full stop keeps its words as they are" {
                TemplatedResumeLinePolicy().compose(factSaying("Ran the team")) shouldBe "Ran the team"
            }
        },
    )
