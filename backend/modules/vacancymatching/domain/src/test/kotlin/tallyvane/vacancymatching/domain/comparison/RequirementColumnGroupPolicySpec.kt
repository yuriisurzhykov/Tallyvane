package tallyvane.vacancymatching.domain.comparison

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import kotlin.uuid.Uuid

private val REQUIREMENT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")

private fun coverage(level: RequirementCoverageLevel, priority: RequirementCoveragePriority) =
    RequirementCoverage(REQUIREMENT_ID, priority, level, emptyList(), null, false)

class RequirementColumnGroupPolicySpec :
    StringSpec(
        {
            "shows a nice-to-have requirement apart, whatever its level" {
                val policy = RequirementColumnGroupPolicy()

                policy.groupOf(
                    coverage(RequirementCoverageLevel.Present, RequirementCoveragePriority.NiceToHave),
                ) shouldBe
                    RequirementColumnGroup.NiceToHave
            }

            "shows a fully proven required requirement as covered" {
                val policy = RequirementColumnGroupPolicy()

                policy.groupOf(
                    coverage(RequirementCoverageLevel.Present, RequirementCoveragePriority.Required),
                ) shouldBe
                    RequirementColumnGroup.RequiredCovered
            }

            "shows a required requirement that is not fully proven as missing" {
                val policy = RequirementColumnGroupPolicy()

                policy.groupOf(
                    coverage(RequirementCoverageLevel.Partial, RequirementCoveragePriority.Required),
                ) shouldBe
                    RequirementColumnGroup.RequiredMissing
            }
        },
    )
