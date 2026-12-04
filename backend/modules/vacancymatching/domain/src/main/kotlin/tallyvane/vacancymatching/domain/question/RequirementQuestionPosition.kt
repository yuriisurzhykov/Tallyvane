package tallyvane.vacancymatching.domain.question

import kotlin.uuid.Uuid

/**
 * Where the next question stands: the requirement it asks about, its number among the questions of the vacancy, and how
 * many questions the vacancy has in all.
 */
public class RequirementQuestionPosition(
    public val requirementId: Uuid,
    public val number: Int,
    public val total: Int,
) {
    override fun equals(other: Any?): Boolean = other is RequirementQuestionPosition &&
        other.requirementId == requirementId &&
        other.number == number &&
        other.total == total

    override fun hashCode(): Int = listOf(requirementId, number, total).hashCode()

    override fun toString(): String = "RequirementQuestionPosition($requirementId, $number of $total)"
}
