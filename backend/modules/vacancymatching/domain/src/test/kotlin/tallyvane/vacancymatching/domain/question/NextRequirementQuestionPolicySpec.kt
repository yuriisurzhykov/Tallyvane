package tallyvane.vacancymatching.domain.question

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import tallyvane.vacancymatching.domain.comparison.ComparisonKey
import tallyvane.vacancymatching.domain.comparison.ComparisonStamp
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ACCOUNT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a0")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b0")
private val FIRST: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val SECOND: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val THIRD: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a3")
private val STAMP = ComparisonStamp(1L, Instant.parse("2026-12-01T09:00:00Z"), emptySet())

private fun coverage(
    id: Uuid,
    level: RequirementCoverageLevel = RequirementCoverageLevel.Missing,
    priority: RequirementCoveragePriority = RequirementCoveragePriority.Required,
    answered: Boolean = false,
) = RequirementCoverage(id, priority, level, emptyList(), null, answered)

private fun comparisonWith(vararg coverages: RequirementCoverage): VacancyExperienceComparison =
    VacancyExperienceComparison.compared(ComparisonKey(ACCOUNT, VACANCY), coverages.toList(), STAMP)

class NextRequirementQuestionPolicySpec :
    StringSpec(
        {
            "asks about the first required requirement that owes a question" {
                val policy = NextRequirementQuestionPolicy()

                val position = policy.next(
                    comparisonWith(
                        coverage(FIRST, RequirementCoverageLevel.Present),
                        coverage(SECOND),
                        coverage(THIRD),
                    ),
                ).shouldNotBeNull()

                position.requirementId shouldBe SECOND
            }

            "skips nice-to-have requirements when choosing the next question" {
                val policy = NextRequirementQuestionPolicy()

                val position = policy.next(
                    comparisonWith(
                        coverage(FIRST, priority = RequirementCoveragePriority.NiceToHave),
                        coverage(SECOND),
                    ),
                ).shouldNotBeNull()

                position.requirementId shouldBe SECOND
            }

            "numbers the question after the answered ones and totals the required ones" {
                val policy = NextRequirementQuestionPolicy()

                val position = policy.next(
                    comparisonWith(
                        coverage(FIRST, answered = true),
                        coverage(SECOND),
                        coverage(THIRD, RequirementCoverageLevel.Present),
                    ),
                ).shouldNotBeNull()

                position.number shouldBe 2
                position.total shouldBe 2
            }

            "gives nothing when no required requirement owes a question" {
                val policy = NextRequirementQuestionPolicy()

                policy.next(
                    comparisonWith(
                        coverage(FIRST, RequirementCoverageLevel.Present),
                        coverage(SECOND, priority = RequirementCoveragePriority.NiceToHave),
                    ),
                ).shouldBeNull()
            }
        },
    )
