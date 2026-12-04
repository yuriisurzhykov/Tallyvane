package tallyvane.resume.domain.line

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val SAID_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")

private val KNOWN_FACTS: List<ResumeSourceFact> = listOf(
    ResumeSourceFact(
        FACT,
        null,
        "result",
        "Cut the database cost by 30 percent",
        "quote",
        listOf("Kotlin", "PostgreSQL"),
        listOf(30.0),
        SAID_AT,
    ),
)

class UnconfirmedKnowledgeInResumeLinePolicySpec :
    StringSpec(
        {
            val policy = UnconfirmedKnowledgeInResumeLinePolicy()

            "a number a fact gives is confirmed" {
                policy.findUnconfirmed("Cut costs by 30 percent", KNOWN_FACTS, emptyList()).shouldBeEmpty()
            }

            "a number no fact gives is reported as the text wrote it" {
                policy.findUnconfirmed("Cut costs by 45 percent", KNOWN_FACTS, emptyList()) shouldBe listOf("45")
            }

            "grouped thousands are one number" {
                policy.findUnconfirmed("Saved 2 000 000 dollars", KNOWN_FACTS, emptyList()) shouldBe listOf("2000000")
            }

            "a digit inside a name is not read as a number" {
                policy.findUnconfirmed("Built B2B tools", KNOWN_FACTS, emptyList()).shouldBeEmpty()
            }

            "a known name no fact names is reported" {
                policy.findUnconfirmed("Wrote Terraform modules", KNOWN_FACTS, listOf("Terraform")) shouldBe
                    listOf("Terraform")
            }

            "a known name a technology of a fact gives is confirmed, case aside" {
                policy.findUnconfirmed("Wrote kotlin services", KNOWN_FACTS, listOf("Kotlin")).shouldBeEmpty()
            }

            "a known name a fact mentions in its text is confirmed" {
                policy.findUnconfirmed("Improved database speed", KNOWN_FACTS, listOf("Database")).shouldBeEmpty()
            }

            "names match whole words only" {
                policy.findUnconfirmed("Used Javascript", KNOWN_FACTS, listOf("Java")).shouldBeEmpty()
            }

            "a name with symbols is matched as it is written" {
                policy.findUnconfirmed("Wrote C++ code", KNOWN_FACTS, listOf("C++")) shouldBe listOf("C++")
            }

            "a blank name is never reported" {
                policy.findUnconfirmed("Wrote code", KNOWN_FACTS, listOf(" ")).shouldBeEmpty()
            }
        },
    )
