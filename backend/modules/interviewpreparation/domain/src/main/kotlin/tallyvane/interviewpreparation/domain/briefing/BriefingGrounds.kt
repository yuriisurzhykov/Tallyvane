package tallyvane.interviewpreparation.domain.briefing

import kotlin.uuid.Uuid

/**
 * What a briefing may cite for one account and one vacancy: the facts the person has, the requirements of the
 * vacancy, and the requirements that are still open. A reference outside these sets is an invented one.
 */
public class BriefingGrounds(
    public val factIds: Set<Uuid>,
    public val requirementIds: Set<Uuid>,
    public val openRequirementIds: Set<Uuid>,
) {
    override fun equals(other: Any?): Boolean = other is BriefingGrounds &&
        other.factIds == factIds &&
        other.requirementIds == requirementIds &&
        other.openRequirementIds == openRequirementIds

    override fun hashCode(): Int = listOf(factIds, requirementIds, openRequirementIds).hashCode()

    override fun toString(): String = "BriefingGrounds(${factIds.size} facts, ${requirementIds.size} requirements, " +
        "${openRequirementIds.size} open)"
}
