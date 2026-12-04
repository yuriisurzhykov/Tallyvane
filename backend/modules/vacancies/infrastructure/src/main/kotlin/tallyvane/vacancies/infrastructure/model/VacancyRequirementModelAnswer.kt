package tallyvane.vacancies.infrastructure.model

import kotlinx.serialization.Serializable
import tallyvane.vacancies.domain.requirement.ProposedVacancyRequirement
import tallyvane.vacancies.domain.requirement.VacancyRequirementPriority

/**
 * One requirement as the spec answers it. [priority] is `required` or `nice_to_have`.
 */
@Serializable
internal class VacancyRequirementModelAnswer(
    val phrase: String,
    val summary: String = "",
    val priority: String,
    val skills: List<String> = emptyList(),
) {
    /**
     * The requirement as the domain takes it, or null when its priority is one the spec does not name.
     */
    fun proposed(): ProposedVacancyRequirement? = VacancyRequirementPriority.keyed(priority)?.let {
        ProposedVacancyRequirement(phrase, summary, it, skills)
    }
}
