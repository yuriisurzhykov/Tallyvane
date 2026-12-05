package tallyvane.resume.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.resume.application.usecase.edit.EditResumeLineTextOutcome.Failed

/**
 * What each refusal to change the text of a line answers with. A line of another person is unknown, and a refusal keeps
 * nothing.
 */
internal class EditResumeLineTextProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.UnknownLine -> missing(UNKNOWN_LINE)
        is Failed.EmptyText -> malformed(EMPTY_TEXT)
        is Failed.TooLongText -> invalid(emptyList(), TOO_LONG_TEXT)
        is Failed.Frozen -> conflicting(FROZEN)
    }

    override fun toString(): String = "EditResumeLineTextProblems"

    private companion object {
        const val UNKNOWN_LINE = "This line was not found."
        const val EMPTY_TEXT = "Write some text first."
        const val TOO_LONG_TEXT = "This text is too long."
        const val FROZEN = "This résumé was sent and cannot be changed."
    }
}
