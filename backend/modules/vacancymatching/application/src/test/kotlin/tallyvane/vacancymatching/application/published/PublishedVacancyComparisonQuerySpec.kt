package tallyvane.vacancymatching.application.published

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepositoryFake
import tallyvane.vacancymatching.contract.model.RequirementCoverageView
import tallyvane.vacancymatching.contract.model.VacancyComparisonSummaryView
import tallyvane.vacancymatching.contract.model.VacancyComparisonView
import tallyvane.vacancymatching.domain.comparison.ComparisonKey
import tallyvane.vacancymatching.domain.comparison.ComparisonStamp
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val OTHER_VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val OPEN_REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val NICE_REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")

private fun openComparison(account: Uuid, vacancy: Uuid): VacancyExperienceComparison =
    VacancyExperienceComparison.compared(
        ComparisonKey(account, vacancy),
        listOf(
            RequirementCoverage(
                OPEN_REQUIREMENT,
                RequirementCoveragePriority.Required,
                RequirementCoverageLevel.Missing,
                emptyList(),
                null,
                false,
            ),
            RequirementCoverage(
                NICE_REQUIREMENT,
                RequirementCoveragePriority.NiceToHave,
                RequirementCoverageLevel.Partial,
                listOf(FACT),
                null,
                false,
            ),
        ),
        ComparisonStamp(1L, AT, setOf(FACT)),
    )

private fun closedComparison(account: Uuid, vacancy: Uuid): VacancyExperienceComparison =
    VacancyExperienceComparison.compared(
        ComparisonKey(account, vacancy),
        listOf(
            RequirementCoverage(
                OPEN_REQUIREMENT,
                RequirementCoveragePriority.Required,
                RequirementCoverageLevel.Present,
                listOf(FACT),
                null,
                false,
            ),
        ),
        ComparisonStamp(1L, AT, setOf(FACT)),
    )

class PublishedVacancyComparisonQuerySpec :
    StringSpec({
        "shows the comparison of its own account with the coverages in order and the open questions" {
            val comparisons = VacancyExperienceComparisonRepositoryFake()
            comparisons.save(openComparison(ADA, VACANCY))

            PublishedVacancyComparisonQuery(comparisons).comparisonOf(ADA, VACANCY) shouldBe VacancyComparisonView(
                VACANCY,
                listOf(
                    RequirementCoverageView(OPEN_REQUIREMENT, "required", "missing", emptyList(), null),
                    RequirementCoverageView(NICE_REQUIREMENT, "nice_to_have", "partial", listOf(FACT), null),
                ),
                1,
                false,
            )
        }

        "shows an outdated comparison as outdated" {
            val comparisons = VacancyExperienceComparisonRepositoryFake()
            comparisons.save(openComparison(ADA, VACANCY).markedOutdated())

            PublishedVacancyComparisonQuery(comparisons).comparisonOf(ADA, VACANCY)?.outdated shouldBe true
        }

        "gives no comparison to another account" {
            val comparisons = VacancyExperienceComparisonRepositoryFake()
            comparisons.save(openComparison(ADA, VACANCY))

            PublishedVacancyComparisonQuery(comparisons).comparisonOf(EVE, VACANCY).shouldBeNull()
        }

        "lists only the comparisons of the account with open required questions, with their compared time" {
            val comparisons = VacancyExperienceComparisonRepositoryFake()
            comparisons.save(openComparison(ADA, VACANCY))
            comparisons.save(closedComparison(ADA, OTHER_VACANCY))
            comparisons.save(openComparison(EVE, VACANCY))

            PublishedVacancyComparisonQuery(comparisons).comparisonsWithOpenQuestionsOf(ADA) shouldContainExactly
                listOf(VacancyComparisonSummaryView(VACANCY, 1, AT))
        }
    })
