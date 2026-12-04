package tallyvane.vacancymatching.application.model.naming

import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority

/**
 * The names the priorities of requirements go by outside this module, and the priority a name stands for.
 */
internal class RequirementCoveragePriorityNames {
    fun nameOf(priority: RequirementCoveragePriority): String = when (priority) {
        RequirementCoveragePriority.Required -> "required"
        RequirementCoveragePriority.NiceToHave -> "nice_to_have"
    }

    fun priorityNamed(name: String): RequirementCoveragePriority? =
        RequirementCoveragePriority.entries.firstOrNull { nameOf(it) == name }

    override fun toString(): String = "RequirementCoveragePriorityNames"
}
