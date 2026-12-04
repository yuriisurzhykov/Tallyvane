package tallyvane.vacancymatching.application.flow

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.vacancies.contract.model.VacancyRequirementView
import tallyvane.vacancies.contract.model.VacancyView
import tallyvane.vacancymatching.application.model.screen.ComparisonCountView
import tallyvane.vacancymatching.application.model.screen.ComparisonRowView
import tallyvane.vacancymatching.application.model.screen.RequirementQuestionView
import tallyvane.vacancymatching.domain.comparison.ComparisonKey
import tallyvane.vacancymatching.domain.comparison.ComparisonStamp
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val FIRST: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val SECOND: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
private val THIRD: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c3")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val OTHER_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val GONE_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f3")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")

private fun requirement(id: Uuid, priority: String, summary: String, phrase: String) = VacancyRequirementView(
    id,
    phrase,
    0,
    phrase.length,
    summary,
    priority,
    emptyList(),
)

private val VACANCY_VIEW = VacancyView(
    VACANCY,
    "Acme",
    "Developer",
    null,
    "text",
    AT,
    listOf(
        requirement(FIRST, "required", "Kotlin", "Kotlin in production"),
        requirement(SECOND, "nice_to_have", "Kafka", "Kafka a plus"),
        requirement(THIRD, "required", "Terraform", "Terraform know-how"),
    ),
)

private fun fact(id: Uuid, quotes: List<String>) = ExperienceFactView(
    id,
    null,
    "result",
    "text",
    quotes,
    emptyList(),
    emptyList(),
    emptyList(),
    AT,
)

private val EXPERIENCE = WorkExperienceView(
    emptyList(),
    listOf(fact(FACT, listOf("first quote", "second quote")), fact(OTHER_FACT, listOf("other"))),
    emptyList(),
    1,
)

private fun coverage(
    id: Uuid,
    priority: RequirementCoveragePriority,
    level: RequirementCoverageLevel,
    facts: List<Uuid> = emptyList(),
    note: String? = null,
    answered: Boolean = false,
) = RequirementCoverage(id, priority, level, facts, note, answered)

private fun comparisonOf(vararg coverages: RequirementCoverage): VacancyExperienceComparison =
    VacancyExperienceComparison.compared(
        ComparisonKey(ADA, VACANCY),
        coverages.toList(),
        ComparisonStamp(1L, AT, setOf(FACT, OTHER_FACT)),
    )

class ComparisonScreenFlowSpec :
    StringSpec({
        "shows the rows in the vacancy's order, skips a requirement without a coverage, and names the columns" {
            val comparison = comparisonOf(
                coverage(
                    SECOND,
                    RequirementCoveragePriority.NiceToHave,
                    RequirementCoverageLevel.Partial,
                    listOf(FACT),
                ),
                coverage(FIRST, RequirementCoveragePriority.Required, RequirementCoverageLevel.Present, listOf(FACT)),
            )

            val screen = ComparisonScreenFlow().assemble(VACANCY_VIEW, comparison, EXPERIENCE)

            screen.rows shouldContainExactly listOf(
                ComparisonRowView(FIRST, "required_covered", "Kotlin", "present", "first quote", 0, 20),
                ComparisonRowView(SECOND, "nice_to_have", "Kafka", "partial", "first quote", 0, 12),
            )
        }

        "takes the first quote of the first fact that still exists as the evidence" {
            val comparison = comparisonOf(
                coverage(
                    FIRST,
                    RequirementCoveragePriority.Required,
                    RequirementCoverageLevel.Present,
                    listOf(GONE_FACT, OTHER_FACT, FACT),
                ),
            )

            val row = ComparisonScreenFlow().assemble(VACANCY_VIEW, comparison, EXPERIENCE).rows.single()

            row.evidence shouldBe "other"
        }

        "shows no evidence when the fact is gone, and never shows the note the model wrote" {
            val comparison = comparisonOf(
                coverage(
                    FIRST,
                    RequirementCoveragePriority.Required,
                    RequirementCoverageLevel.Partial,
                    listOf(GONE_FACT),
                    "the model's note",
                ),
            )

            val row = ComparisonScreenFlow().assemble(VACANCY_VIEW, comparison, EXPERIENCE).rows.single()

            row.evidence.shouldBeNull()
        }

        "counts the closed and total required requirements and names the next question" {
            val comparison = comparisonOf(
                coverage(FIRST, RequirementCoveragePriority.Required, RequirementCoverageLevel.Missing),
                coverage(THIRD, RequirementCoveragePriority.Required, RequirementCoverageLevel.Present, listOf(FACT)),
            )

            val screen = ComparisonScreenFlow().assemble(VACANCY_VIEW, comparison, EXPERIENCE)

            screen.count shouldBe ComparisonCountView("Acme", "Developer", 1, 2, 1)
            screen.nextQuestion shouldBe RequirementQuestionView(FIRST, "Kotlin in production", 1, 1)
            screen.outdated shouldBe false
        }

        "marks the screen outdated when the comparison is outdated" {
            val comparison = comparisonOf(
                coverage(FIRST, RequirementCoveragePriority.Required, RequirementCoverageLevel.Missing),
            ).markedOutdated()

            ComparisonScreenFlow().assemble(VACANCY_VIEW, comparison, EXPERIENCE).outdated shouldBe true
        }
    })
