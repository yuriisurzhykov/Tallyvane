package tallyvane.vacancymatching.domain.coverage

import kotlin.uuid.Uuid

/**
 * One requirement of a vacancy as the comparison needs it: its phrase and summary, whether the vacancy requires it, and
 * the skills it names. The phrase and the summary are text from the vacancy, so they never appear in [toString].
 */
public class RequirementToCover(
    public val id: Uuid,
    public val phrase: String,
    public val summary: String,
    public val priority: RequirementCoveragePriority,
    public val skills: List<String>,
) {
    override fun equals(other: Any?): Boolean = other is RequirementToCover &&
        other.id == id &&
        other.phrase == phrase &&
        other.summary == summary &&
        other.priority == priority &&
        other.skills == skills

    override fun hashCode(): Int = listOf(id, phrase, summary, priority, skills).hashCode()

    override fun toString(): String = "RequirementToCover($id)"
}
