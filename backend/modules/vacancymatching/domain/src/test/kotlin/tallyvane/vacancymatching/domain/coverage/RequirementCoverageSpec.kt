package tallyvane.vacancymatching.domain.coverage

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlin.uuid.Uuid

private val REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")

private fun coverage(
    level: RequirementCoverageLevel,
    answered: Boolean,
) = RequirementCoverage(REQUIREMENT, RequirementCoveragePriority.Required, level, emptyList(), null, answered)

class RequirementCoverageSpec :
    StringSpec(
        {
            "refreshing keeps an answer the person already gave" {
                val answered = coverage(RequirementCoverageLevel.Missing, answered = true)

                val refreshed = answered.refreshedWith(coverage(RequirementCoverageLevel.Missing, answered = false))

                refreshed.answered shouldBe true
            }

            "refreshing an unanswered coverage with a remembered never-had makes it answered" {
                val open = coverage(RequirementCoverageLevel.Missing, answered = false)

                val refreshed = open.refreshedWith(coverage(RequirementCoverageLevel.NeverHad, answered = true))

                refreshed.level shouldBe RequirementCoverageLevel.NeverHad
                refreshed.answered shouldBe true
                refreshed.needsQuestion() shouldBe false
            }

            "refreshing an unanswered coverage with a fresh proposal keeps it unanswered" {
                val open = coverage(RequirementCoverageLevel.Missing, answered = false)

                val refreshed = open.refreshedWith(coverage(RequirementCoverageLevel.Partial, answered = false))

                refreshed.level shouldBe RequirementCoverageLevel.Partial
                refreshed.answered shouldBe false
            }
        },
    )
