package tallyvane.interviewpreparation.domain.briefing

import kotlin.uuid.Uuid

/**
 * The one place where the rule "every point rests on something known" is held.
 * A point may cite only facts and requirements that exist, so unknown citations are removed from it, and a point
 * left without any citation of its kind is dropped. A blank point, or one longer than 300 characters, is dropped.
 */
public class InterviewBriefingGroundingPolicy {
    /**
     * The [sections] with only what [known] backs up, at most five points in each list, in their original order.
     * A point about the person must name a known fact, a point about the company a known requirement, and a point
     * to close an open requirement. The question to ask is kept as it is.
     */
    public fun accept(sections: InterviewBriefingSections, known: BriefingGrounds): InterviewBriefingSections =
        InterviewBriefingSections(
            aboutYou = keptPoints(sections.aboutYou) { point ->
                point.restrictedTo(known.factIds, known.requirementIds).takeIf { it.factIds.isNotEmpty() }
            },
            aboutCompany = keptPoints(sections.aboutCompany) { point ->
                point.restrictedTo(known.factIds, known.requirementIds).takeIf { it.requirementIds.isNotEmpty() }
            },
            toClose = keptPoints(sections.toClose) { point ->
                point.restrictedTo(known.factIds, known.openRequirementIds).takeIf { it.requirementIds.isNotEmpty() }
            },
            questionToAsk = sections.questionToAsk,
        )

    private fun keptPoints(
        points: List<InterviewBriefingPoint>,
        grounded: (InterviewBriefingPoint) -> InterviewBriefingPoint?,
    ): List<InterviewBriefingPoint> = points.filter(::isWritable).mapNotNull(grounded).take(MAXIMUM_POINTS)

    private fun isWritable(point: InterviewBriefingPoint): Boolean =
        point.text.isNotBlank() && point.text.length <= LONGEST_POINT

    private fun InterviewBriefingPoint.restrictedTo(
        facts: Set<Uuid>,
        requirements: Set<Uuid>,
    ): InterviewBriefingPoint = InterviewBriefingPoint(
        text,
        factIds.filter { it in facts },
        requirementIds.filter { it in requirements },
    )

    override fun toString(): String = "InterviewBriefingGroundingPolicy"

    private companion object {
        const val MAXIMUM_POINTS = 5
        const val LONGEST_POINT = 300
    }
}
