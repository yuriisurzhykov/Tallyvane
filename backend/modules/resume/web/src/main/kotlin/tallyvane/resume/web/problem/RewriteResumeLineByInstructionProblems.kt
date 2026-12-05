package tallyvane.resume.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionOutcome.Failed

/**
 * What each refusal to rewrite a line answers with. A model that fails and a spent day's allowance keep the line as it
 * was, and so does every other refusal.
 */
internal class RewriteResumeLineByInstructionProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.UnknownLine -> missing(UNKNOWN_LINE)
        is Failed.EmptyText -> malformed(EMPTY_TEXT)
        is Failed.TooLongText -> invalid(emptyList(), TOO_LONG_TEXT)
        is Failed.Frozen -> conflicting(FROZEN)
        is Failed.ModelUnavailable -> unavailable(MODEL_UNAVAILABLE)
        is Failed.BudgetSpent -> slowDown(BUDGET_SPENT)
    }

    override fun toString(): String = "RewriteResumeLineByInstructionProblems"

    private companion object {
        const val UNKNOWN_LINE = "This line was not found."
        const val EMPTY_TEXT = "Write some text first."
        const val TOO_LONG_TEXT = "This text is too long."
        const val FROZEN = "This résumé was sent and cannot be changed."
        const val MODEL_UNAVAILABLE = "The résumé cannot be written right now. Try again later."
        const val BUDGET_SPENT = "Today's limit is used up, try again tomorrow."
    }
}
