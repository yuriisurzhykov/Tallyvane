package tallyvane.vacancymatching.application.model.screen

/**
 * The count at the top of the comparison screen: the company and position of the vacancy, how many of its required
 * requirements are closed out of how many there are, and how many questions are still open.
 */
public class ComparisonCountView(
    public val company: String?,
    public val position: String?,
    public val closed: Int,
    public val total: Int,
    public val openQuestions: Int,
) {
    override fun equals(other: Any?): Boolean = other is ComparisonCountView &&
        other.company == company &&
        other.position == position &&
        other.closed == closed &&
        other.total == total &&
        other.openQuestions == openQuestions

    override fun hashCode(): Int = listOf(company, position, closed, total, openQuestions).hashCode()

    override fun toString(): String = "ComparisonCountView($closed of $total)"
}
