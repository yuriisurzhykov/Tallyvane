package tallyvane.vacancies.domain.requirement

import kotlin.uuid.Uuid

/**
 * One requirement of a vacancy: a phrase copied exactly from the vacancy text, the place where it stands in that text,
 * and what it asks for. The phrase is `text.substring(start, end)`.
 */
@Suppress("LongParameterList") // A requirement is these facts, and each one is checked by its own name.
public class VacancyRequirement(
    public val id: Uuid,
    public val phrase: String,
    public val start: Int,
    public val end: Int,
    public val summary: String,
    public val priority: VacancyRequirementPriority,
    public val skills: List<String>,
) {
    override fun equals(other: Any?): Boolean = other is VacancyRequirement &&
        other.id == id &&
        other.phrase == phrase &&
        other.start == start &&
        other.end == end &&
        other.summary == summary &&
        other.priority == priority &&
        other.skills == skills

    override fun hashCode(): Int = listOf(id, phrase, start, end, summary, priority, skills).hashCode()

    override fun toString(): String = "VacancyRequirement($id)"
}
