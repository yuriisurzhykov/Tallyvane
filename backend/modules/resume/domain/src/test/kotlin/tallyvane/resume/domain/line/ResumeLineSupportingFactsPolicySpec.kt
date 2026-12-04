package tallyvane.resume.domain.line

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val CITED: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val REQUESTS: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val TERRAFORM: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f3")
private val ROWS: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f4")
private val TEAM: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f5")
private val SAID_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")

private val COST_FACT = fact(CITED, "Cut the database cost by 30 percent", listOf("Kotlin"), listOf(30.0))
private val REQUESTS_FACT = fact(REQUESTS, "Served 2 000 000 requests a day", emptyList(), listOf(2000000.0))
private val ROWS_FACT = fact(ROWS, "Moved 2 million rows", emptyList(), listOf(2000000.0))
private val TERRAFORM_FACT = fact(TERRAFORM, "Wrote Terraform modules", listOf("Terraform"), emptyList())
private val TEAM_FACT = fact(TEAM, "Led 4 engineers on Terraform", listOf("Terraform"), listOf(4.0))

class ResumeLineSupportingFactsPolicySpec :
    StringSpec(
        {
            val policy = ResumeLineSupportingFactsPolicy(listOf("Terraform", "Kotlin"))

            "a number the cited facts give needs no other fact" {
                backing(policy, "Cut costs by 30 percent", listOf(COST_FACT), listOf(COST_FACT)).shouldBeEmpty()
            }

            "a number another fact gives is backed by that fact" {
                val cited = listOf(COST_FACT)
                backing(policy, "Served 2 000 000 requests", cited, listOf(COST_FACT, REQUESTS_FACT)) shouldBe
                    listOf(REQUESTS)
            }

            "the first fact in the given order that gives a number is taken" {
                val first = listOf(REQUESTS_FACT, ROWS_FACT)
                val second = listOf(ROWS_FACT, REQUESTS_FACT)
                backing(policy, "Handled 2000000 rows", listOf(COST_FACT), first) shouldBe listOf(REQUESTS)
                backing(policy, "Handled 2000000 rows", listOf(COST_FACT), second) shouldBe listOf(ROWS)
            }

            "a number no fact gives adds nothing" {
                backing(policy, "Led 45 teams", listOf(COST_FACT), listOf(COST_FACT, REQUESTS_FACT)).shouldBeEmpty()
            }

            "a known name another fact gives is backed by that fact" {
                val cited = listOf(COST_FACT)
                backing(policy, "Wrote Terraform modules", cited, listOf(COST_FACT, TERRAFORM_FACT)) shouldBe
                    listOf(TERRAFORM)
            }

            "a known name the cited facts give adds nothing" {
                val cited = listOf(COST_FACT)
                backing(policy, "Wrote Kotlin services", cited, listOf(COST_FACT, TERRAFORM_FACT)).shouldBeEmpty()
            }

            "a number and a name one fact gives add that fact once" {
                val cited = listOf(COST_FACT)
                backing(policy, "Led 4 engineers on Terraform", cited, listOf(COST_FACT, TEAM_FACT)) shouldBe
                    listOf(TEAM)
            }

            "a name outside the known names adds nothing" {
                val none = ResumeLineSupportingFactsPolicy(emptyList())
                backing(none, "Wrote Terraform modules", listOf(COST_FACT), listOf(COST_FACT, TERRAFORM_FACT))
                    .shouldBeEmpty()
            }
        },
    )

private fun backing(
    policy: ResumeLineSupportingFactsPolicy,
    text: String,
    cited: List<ResumeSourceFact>,
    all: List<ResumeSourceFact>,
): List<Uuid> = policy.supportingFactIds(text, cited, all)

private fun fact(id: Uuid, text: String, technologies: List<String>, figures: List<Double>): ResumeSourceFact =
    ResumeSourceFact(id, null, "result", text, text, technologies, figures, SAID_AT)
