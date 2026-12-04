package tallyvane.vacancymatching.application.usecase.decline

import tallyvane.vacancymatching.application.model.target.RequirementTarget
import kotlin.uuid.Uuid

/**
 * Asks for the requirement [target] of [account] to be declared as never had: the person has no experience of it.
 */
public class DeclineUncoveredRequirementQuestionRequest(
    public val account: Uuid,
    public val target: RequirementTarget,
) {
    override fun toString(): String = "DeclineUncoveredRequirementQuestionRequest($account, ${target.requirementId})"
}
