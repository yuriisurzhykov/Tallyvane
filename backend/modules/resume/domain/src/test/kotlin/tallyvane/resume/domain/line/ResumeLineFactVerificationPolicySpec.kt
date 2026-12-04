package tallyvane.resume.domain.line

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val COST_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val SERVICE_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val SAID_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")

private val COST: ResumeSourceFact = ResumeSourceFact(
    COST_FACT,
    null,
    "result",
    "Cut the database cost by 30 percent",
    "quote",
    listOf("PostgreSQL"),
    listOf(30.0),
    SAID_AT,
)

private val SERVICE: ResumeSourceFact = ResumeSourceFact(
    SERVICE_FACT,
    null,
    "technology",
    "Wrote the Kotlin service",
    "quote",
    listOf("Kotlin"),
    emptyList(),
    SAID_AT,
)

private val EVERY_FACT: List<ResumeSourceFact> = listOf(COST, SERVICE)

class ResumeLineFactVerificationPolicySpec :
    StringSpec(
        {
            val policy = ResumeLineFactVerificationPolicy()

            "a blank text is refused" {
                policy.accept("   ", listOf(COST), EVERY_FACT) shouldBe false
            }

            "a text of 250 characters is kept and one of 251 is refused" {
                policy.accept("a".repeat(250), listOf(COST), EVERY_FACT) shouldBe true
                policy.accept("a".repeat(251), listOf(COST), EVERY_FACT) shouldBe false
            }

            "a number a cited fact gives is kept" {
                policy.accept("Cut costs by 30 percent", listOf(COST), EVERY_FACT) shouldBe true
            }

            "a number no cited fact gives is refused" {
                policy.accept("Cut costs by 45 percent", listOf(COST), EVERY_FACT) shouldBe false
            }

            "a number only an uncited fact gives is refused" {
                policy.accept("Cut costs by 30 percent", listOf(SERVICE), EVERY_FACT) shouldBe false
            }

            "a technology of a cited fact is kept, case aside" {
                policy.accept("Wrote kotlin services", listOf(SERVICE), EVERY_FACT) shouldBe true
            }

            "a technology of an uncited fact is refused" {
                policy.accept("Wrote kotlin services", listOf(COST), EVERY_FACT) shouldBe false
            }

            "a technology no fact names is not checked" {
                policy.accept("Wrote Terraform modules", listOf(COST), EVERY_FACT) shouldBe true
            }

            "a technology is matched as a whole word" {
                policy.accept("Wrote Kotlinx services", listOf(COST), EVERY_FACT) shouldBe true
            }
        },
    )
