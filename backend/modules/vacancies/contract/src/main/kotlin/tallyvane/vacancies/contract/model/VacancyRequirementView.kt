package tallyvane.vacancies.contract.model

import kotlin.uuid.Uuid

/**
 * One requirement of a vacancy as other modules read it: the phrase exactly as the vacancy text has it, where that
 * phrase starts and ends in the text, and what it asks for.
 */
@Suppress("LongParameterList") // A requirement is these facts, and each one is read by its own name.
public class VacancyRequirementView(
    public val id: Uuid,
    public val phrase: String,
    public val start: Int,
    public val end: Int,
    public val summary: String,
    // Either `required` or `nice_to_have`, as the API names them.
    public val priority: String,
    public val skills: List<String>,
) {
    override fun equals(other: Any?): Boolean = other is VacancyRequirementView &&
        other.id == id &&
        other.phrase == phrase &&
        other.start == start &&
        other.end == end &&
        other.summary == summary &&
        other.priority == priority &&
        other.skills == skills

    override fun hashCode(): Int = listOf(id, phrase, start, end, summary, priority, skills).hashCode()

    override fun toString(): String = "VacancyRequirementView($id)"
}
