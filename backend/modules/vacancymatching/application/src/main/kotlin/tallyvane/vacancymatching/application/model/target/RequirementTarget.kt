package tallyvane.vacancymatching.application.model.target

import kotlin.uuid.Uuid

/**
 * One requirement of one vacancy, named by the ids the person sees it with.
 */
public class RequirementTarget(public val vacancyId: Uuid, public val requirementId: Uuid) {
    override fun equals(other: Any?): Boolean = other is RequirementTarget &&
        other.vacancyId == vacancyId &&
        other.requirementId == requirementId

    override fun hashCode(): Int = listOf(vacancyId, requirementId).hashCode()

    override fun toString(): String = "RequirementTarget($vacancyId, $requirementId)"
}
