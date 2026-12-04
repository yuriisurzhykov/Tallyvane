package tallyvane.vacancymatching.application.model.naming

import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel

/**
 * The names the coverage levels go by outside this module.
 */
internal class RequirementCoverageLevelNames {
    fun nameOf(level: RequirementCoverageLevel): String = when (level) {
        RequirementCoverageLevel.Present -> "present"
        RequirementCoverageLevel.Partial -> "partial"
        RequirementCoverageLevel.Missing -> "missing"
        RequirementCoverageLevel.NeverHad -> "never_had"
    }

    override fun toString(): String = "RequirementCoverageLevelNames"
}
