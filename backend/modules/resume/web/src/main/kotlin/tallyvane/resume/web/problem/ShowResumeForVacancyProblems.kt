package tallyvane.resume.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.resume.application.usecase.show.ShowResumeForVacancyOutcome.Failed

/**
 * What the refusal to show a resume answers with: there is no resume for that vacancy yet.
 */
internal class ShowResumeForVacancyProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.NotBuiltYet -> missing(NOT_BUILT_YET)
    }

    override fun toString(): String = "ShowResumeForVacancyProblems"

    private companion object {
        const val NOT_BUILT_YET = "There is no résumé for this vacancy yet."
    }
}
