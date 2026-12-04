package tallyvane.interviewpreparation.domain.briefing

/**
 * The four parts of an interview briefing: what to say about the person, what to say about the company,
 * which requirements of the vacancy are still open, and the one question to ask the employer.
 * The question is free text from the model and is kept as it is.
 */
public class InterviewBriefingSections(
    public val aboutYou: List<InterviewBriefingPoint>,
    public val aboutCompany: List<InterviewBriefingPoint>,
    public val toClose: List<InterviewBriefingPoint>,
    public val questionToAsk: String?,
) {
    /**
     * Whether any of the three lists of points has a point in it. A briefing with none has nothing to show.
     */
    public fun hasAnyPoint(): Boolean = aboutYou.isNotEmpty() || aboutCompany.isNotEmpty() || toClose.isNotEmpty()

    override fun equals(other: Any?): Boolean = other is InterviewBriefingSections &&
        other.aboutYou == aboutYou &&
        other.aboutCompany == aboutCompany &&
        other.toClose == toClose &&
        other.questionToAsk == questionToAsk

    override fun hashCode(): Int = listOf(aboutYou, aboutCompany, toClose, questionToAsk).hashCode()

    override fun toString(): String =
        "InterviewBriefingSections(${aboutYou.size} about you, ${aboutCompany.size} about company, " +
            "${toClose.size} to close)"
}
