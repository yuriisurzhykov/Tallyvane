package tallyvane.vacancymatching.application.model.screen

import kotlin.uuid.Uuid

/**
 * One row of the comparison screen: a requirement, the column it is shown in, its summary, its level, the quote that
 * proves it when there is one, and where its phrase starts and ends in the vacancy text. Column and level are the names
 * the API uses. The note the model wrote is never part of a row.
 */
@Suppress("LongParameterList") // A row is these facts, and the screen reads each one by its own name.
public class ComparisonRowView(
    public val requirementId: Uuid,
    public val column: String,
    public val summary: String,
    public val level: String,
    public val evidence: String?,
    public val start: Int,
    public val end: Int,
) {
    override fun equals(other: Any?): Boolean = other is ComparisonRowView &&
        other.requirementId == requirementId &&
        other.column == column &&
        other.summary == summary &&
        other.level == level &&
        other.evidence == evidence &&
        other.start == start &&
        other.end == end

    override fun hashCode(): Int = listOf(requirementId, column, summary, level, evidence, start, end).hashCode()

    override fun toString(): String = "ComparisonRowView($requirementId, $level)"
}
