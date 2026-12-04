package tallyvane.vacancies.domain.requirement

/**
 * A requirement as the model proposed it, before the backend has checked that its phrase is really in the text.
 */
public class ProposedVacancyRequirement(
    public val phrase: String,
    public val summary: String,
    public val priority: VacancyRequirementPriority,
    public val skills: List<String>,
) {
    override fun equals(other: Any?): Boolean = other is ProposedVacancyRequirement &&
        other.phrase == phrase &&
        other.summary == summary &&
        other.priority == priority &&
        other.skills == skills

    override fun hashCode(): Int = listOf(phrase, summary, priority, skills).hashCode()

    override fun toString(): String = "ProposedVacancyRequirement"
}
