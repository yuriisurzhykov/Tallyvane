package tallyvane.vacancymatching.application.model.naming

import tallyvane.vacancymatching.domain.comparison.RequirementColumnGroup

/**
 * The names the columns of the comparison screen go by outside this module.
 */
internal class RequirementColumnGroupNames {
    fun nameOf(group: RequirementColumnGroup): String = when (group) {
        RequirementColumnGroup.RequiredCovered -> "required_covered"
        RequirementColumnGroup.RequiredMissing -> "required_missing"
        RequirementColumnGroup.NiceToHave -> "nice_to_have"
    }

    override fun toString(): String = "RequirementColumnGroupNames"
}
