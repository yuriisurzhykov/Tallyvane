package tallyvane.vacancies.domain.requirement

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import tallyvane.platform.kernel.IdGeneratorFake

private const val TEXT = "We need Kotlin daily and Postgres. Kotlin at scale is a plus."
private val KNOWN = setOf("kotlin", "postgres")

private fun proposed(
    phrase: String,
    priority: VacancyRequirementPriority = VacancyRequirementPriority.Required,
    summary: String = "summary",
    skills: List<String> = listOf("kotlin"),
): ProposedVacancyRequirement = ProposedVacancyRequirement(phrase, summary, priority, skills)

private fun accepted(text: String, vararg proposed: ProposedVacancyRequirement): List<VacancyRequirement> =
    RequirementQuoteVerificationPolicy().accept(text, proposed.toList(), RequirementContext(KNOWN, IdGeneratorFake()))

class RequirementQuoteVerificationPolicySpec :
    StringSpec(
        {
            "keeps a phrase found word for word and gives its exact place in the text" {
                val kept = accepted(TEXT, proposed("Postgres"))

                kept shouldHaveSize 1
                kept.single().start shouldBe TEXT.indexOf("Postgres")
                kept.single().end shouldBe TEXT.indexOf("Postgres") + "Postgres".length
                TEXT.substring(kept.single().start, kept.single().end) shouldBe kept.single().phrase
            }

            "drops a phrase that is not in the text" {
                accepted(TEXT, proposed("Haskell expertise")).shouldBeEmpty()
            }

            "keeps only the first of two phrases that overlap" {
                val kept = accepted(TEXT, proposed("Kotlin daily"), proposed("daily and Postgres"))

                kept.map { it.phrase } shouldBe listOf("Kotlin daily")
            }

            "keeps only the first of two phrases that repeat the same text" {
                val kept = accepted(TEXT, proposed("Kotlin"), proposed("Kotlin"))

                kept shouldHaveSize 1
            }

            "lists the kept requirements in the order they stand in the text" {
                val kept = accepted(TEXT, proposed("Postgres"), proposed("Kotlin daily"))

                kept.map { it.phrase } shouldBe listOf("Kotlin daily", "Postgres")
            }

            "keeps at most forty requirements" {
                val many = (1..50).map { proposed("word$it") }
                val text = (1..50).joinToString(" ") { "word$it" }

                accepted(text, *many.toTypedArray()) shouldHaveSize 40
            }

            "cuts a summary to two hundred characters" {
                val kept = accepted(TEXT, proposed("Postgres", summary = "s".repeat(250)))

                kept.single().summary.length shouldBe 200
            }

            "removes a skill the catalog does not list and keeps the rest" {
                val kept = accepted(TEXT, proposed("Postgres", skills = listOf("postgres", "cobol")))

                kept.single().skills shouldBe listOf("postgres")
            }

            "drops a blank phrase" {
                accepted(TEXT, proposed("   ")).shouldBeEmpty()
            }
        },
    )
