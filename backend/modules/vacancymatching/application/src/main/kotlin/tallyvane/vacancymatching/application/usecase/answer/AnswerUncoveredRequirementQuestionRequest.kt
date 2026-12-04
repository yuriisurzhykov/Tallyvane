package tallyvane.vacancymatching.application.usecase.answer

import tallyvane.vacancymatching.application.model.target.RequirementTarget
import kotlin.uuid.Uuid

/**
 * Asks for the words [account] says about a requirement that is not covered yet to be kept and weighed. [channel] is
 * how the words came in; null means the requirement answer.
 */
public class AnswerUncoveredRequirementQuestionRequest(
    public val account: Uuid,
    public val target: RequirementTarget,
    public val words: String,
    public val channel: String?,
) {
    override fun toString(): String =
        "AnswerUncoveredRequirementQuestionRequest($account, ${target.requirementId}, ${words.length} characters)"
}
