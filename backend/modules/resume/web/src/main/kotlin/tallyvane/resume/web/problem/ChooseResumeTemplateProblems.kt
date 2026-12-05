package tallyvane.resume.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.resume.application.usecase.template.ChooseResumeTemplateOutcome.Failed

/**
 * What each refusal to choose a template answers with. An unknown key is refused as not understood, and a frozen resume
 * keeps the template it had.
 */
internal class ChooseResumeTemplateProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.NotBuiltYet -> missing(NOT_BUILT_YET)
        is Failed.UnknownTemplate -> invalid(emptyList(), UNKNOWN_TEMPLATE)
        is Failed.Frozen -> conflicting(FROZEN)
    }

    override fun toString(): String = "ChooseResumeTemplateProblems"

    private companion object {
        const val NOT_BUILT_YET = "There is no résumé for this vacancy yet."
        const val UNKNOWN_TEMPLATE = "This template is not known."
        const val FROZEN = "This résumé was sent and cannot be changed."
    }
}
