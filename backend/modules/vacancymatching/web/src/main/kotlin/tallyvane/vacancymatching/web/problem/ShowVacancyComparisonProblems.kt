package tallyvane.vacancymatching.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.vacancymatching.application.usecase.show.ShowVacancyComparisonOutcome.Failed

/**
 * What each refusal to show a comparison answers with: `404` both for a vacancy that is not the person's and for one
 * that was never compared.
 */
internal class ShowVacancyComparisonProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.UnknownVacancy -> missing(UNKNOWN_VACANCY)
        is Failed.NotComparedYet -> missing(NOT_COMPARED_YET)
    }

    override fun toString(): String = "ShowVacancyComparisonProblems"

    private companion object {
        const val UNKNOWN_VACANCY = "This vacancy was not found."
        const val NOT_COMPARED_YET = "This vacancy has not been compared yet."
    }
}
