package tallyvane.resume.domain.line

import kotlin.uuid.Uuid

/**
 * One requirement of a vacancy as the resume selection sees it: how much it is needed and the ids of the facts of the
 * person that support it. Only a requirement the person meets in full or in part is passed in, with its facts.
 */
public class ResumeRequirementSupport(
    public val importance: ResumeRequirementImportance,
    public val factIds: List<Uuid>,
) {
    override fun equals(other: Any?): Boolean = other is ResumeRequirementSupport &&
        other.importance == importance &&
        other.factIds == factIds

    override fun hashCode(): Int = listOf(importance, factIds).hashCode()

    override fun toString(): String = "ResumeRequirementSupport(${importance.name}, ${factIds.size} facts)"
}
