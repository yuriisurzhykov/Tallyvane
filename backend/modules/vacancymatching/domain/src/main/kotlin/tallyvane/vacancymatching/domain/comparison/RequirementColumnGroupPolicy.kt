package tallyvane.vacancymatching.domain.comparison

import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority

/**
 * Decides the column of the comparison screen a requirement is shown in. A nice-to-have requirement is listed apart;
 * a required one is covered when it is fully proven and missing otherwise.
 */
public class RequirementColumnGroupPolicy {
    /**
     * The column [coverage] is shown in.
     */
    public fun groupOf(coverage: RequirementCoverage): RequirementColumnGroup = when {
        coverage.priority == RequirementCoveragePriority.NiceToHave -> RequirementColumnGroup.NiceToHave
        coverage.isClosed() -> RequirementColumnGroup.RequiredCovered
        else -> RequirementColumnGroup.RequiredMissing
    }

    override fun toString(): String = "RequirementColumnGroupPolicy"
}
