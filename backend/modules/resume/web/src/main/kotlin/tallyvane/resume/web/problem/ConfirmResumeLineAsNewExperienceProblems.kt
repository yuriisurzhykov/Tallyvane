package tallyvane.resume.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.resume.application.usecase.confirm.ConfirmResumeLineAsNewExperienceOutcome.Failed

/**
 * What each refusal to confirm a line as new experience answers with. The words are kept as not yet read when the model
 * fails, and the line itself never changes on a refusal.
 */
internal class ConfirmResumeLineAsNewExperienceProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.UnknownLine -> missing(UNKNOWN_LINE)
        is Failed.EmptyText -> malformed(EMPTY_TEXT)
        is Failed.TooLongText -> invalid(emptyList(), TOO_LONG_TEXT)
        is Failed.Frozen -> conflicting(FROZEN)
        is Failed.NothingToRecord -> conflicting(NOTHING_TO_RECORD)
        is Failed.ModelUnavailable -> unavailable(MODEL_UNAVAILABLE)
        is Failed.BudgetSpent -> slowDown(BUDGET_SPENT)
    }

    override fun toString(): String = "ConfirmResumeLineAsNewExperienceProblems"

    private companion object {
        const val UNKNOWN_LINE = "This line was not found."
        const val EMPTY_TEXT = "Write some text first."
        const val TOO_LONG_TEXT = "This text is too long."
        const val FROZEN = "This résumé was sent and cannot be changed."
        const val NOTHING_TO_RECORD = "Nothing new about your work was found in this line."
        const val MODEL_UNAVAILABLE = "The résumé cannot be written right now. Try again later."
        const val BUDGET_SPENT = "Today's limit is used up, try again tomorrow."
    }
}
