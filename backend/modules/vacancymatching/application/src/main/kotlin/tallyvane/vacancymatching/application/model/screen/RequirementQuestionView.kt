package tallyvane.vacancymatching.application.model.screen

import kotlin.uuid.Uuid

/**
 * The next question the person is asked: the requirement it is about, its phrase as the vacancy has it, and its number
 * among the questions of the vacancy out of the total.
 */
public class RequirementQuestionView(
    public val requirementId: Uuid,
    public val phrase: String,
    public val number: Int,
    public val total: Int,
) {
    override fun equals(other: Any?): Boolean = other is RequirementQuestionView &&
        other.requirementId == requirementId &&
        other.phrase == phrase &&
        other.number == number &&
        other.total == total

    override fun hashCode(): Int = listOf(requirementId, phrase, number, total).hashCode()

    override fun toString(): String = "RequirementQuestionView($requirementId, $number of $total)"
}
