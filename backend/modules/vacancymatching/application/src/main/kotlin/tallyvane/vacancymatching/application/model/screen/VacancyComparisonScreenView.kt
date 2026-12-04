package tallyvane.vacancymatching.application.model.screen

/**
 * The comparison screen of one vacancy: the count, a row per requirement in the vacancy's order, the next question
 * when one is owed, and whether the experience has changed since the comparison was made.
 */
public class VacancyComparisonScreenView(
    public val count: ComparisonCountView,
    public val rows: List<ComparisonRowView>,
    public val nextQuestion: RequirementQuestionView?,
    public val outdated: Boolean,
) {
    override fun equals(other: Any?): Boolean = other is VacancyComparisonScreenView &&
        other.count == count &&
        other.rows == rows &&
        other.nextQuestion == nextQuestion &&
        other.outdated == outdated

    override fun hashCode(): Int = listOf(count, rows, nextQuestion, outdated).hashCode()

    override fun toString(): String = "VacancyComparisonScreenView(rows=${rows.size}, outdated=$outdated)"
}
