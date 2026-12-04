package tallyvane.vacancymatching.domain.reevaluation

import kotlin.uuid.Uuid

/**
 * What the model is asked to evaluate again: the requirements and the living facts it may use. An empty selection
 * means there is nothing new to ask, so the model is not called.
 */
public class RequirementReevaluationSelection(public val requirementIds: List<Uuid>, public val factIds: Set<Uuid>) {
    /**
     * Whether there is nothing to ask the model about.
     */
    public fun isEmpty(): Boolean = requirementIds.isEmpty()

    override fun equals(other: Any?): Boolean = other is RequirementReevaluationSelection &&
        other.requirementIds == requirementIds &&
        other.factIds == factIds

    override fun hashCode(): Int = listOf(requirementIds, factIds).hashCode()

    override fun toString(): String = "RequirementReevaluationSelection(${requirementIds.size})"
}
