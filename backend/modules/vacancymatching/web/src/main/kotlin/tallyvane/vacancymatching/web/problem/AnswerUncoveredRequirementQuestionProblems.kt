package tallyvane.vacancymatching.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionOutcome.Failed

/**
 * What each refusal to answer a requirement question answers with. The words the person sent are never echoed back.
 */
internal class AnswerUncoveredRequirementQuestionProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.EmptyWords -> malformed(EMPTY_WORDS)
        is Failed.TooLongWords -> invalid(emptyList(), TOO_LONG_WORDS)
        is Failed.UnknownChannel -> invalid(emptyList(), UNKNOWN_CHANNEL)
        is Failed.UnknownRequirement -> missing(UNKNOWN_REQUIREMENT)
        is Failed.ModelUnavailable -> unavailable(MODEL_UNAVAILABLE)
        is Failed.BudgetSpent -> slowDown(BUDGET_SPENT)
    }

    override fun toString(): String = "AnswerUncoveredRequirementQuestionProblems"

    private companion object {
        const val EMPTY_WORDS = "Say or type something about your work."
        const val TOO_LONG_WORDS = "That is too long. Send it in parts."
        const val UNKNOWN_CHANNEL = "This way of sending words is not known."
        const val UNKNOWN_REQUIREMENT = "This requirement was not found."
        const val MODEL_UNAVAILABLE = "The comparison cannot be made right now. Try again later."
        const val BUDGET_SPENT = "Today's limit is used up, try again tomorrow."
    }
}
