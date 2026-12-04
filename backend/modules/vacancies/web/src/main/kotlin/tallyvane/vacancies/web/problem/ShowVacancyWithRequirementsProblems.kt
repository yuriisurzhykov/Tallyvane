package tallyvane.vacancies.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.vacancies.application.usecase.show.ShowVacancyWithRequirementsOutcome

/**
 * What a refusal to show a vacancy answers with: `404`, the same for a vacancy that is missing and for one of another
 * account.
 */
internal class ShowVacancyWithRequirementsProblems : Problems<ShowVacancyWithRequirementsOutcome.Failed> {
    override fun Answers.of(failure: ShowVacancyWithRequirementsOutcome.Failed): Problem = when (failure) {
        is ShowVacancyWithRequirementsOutcome.Failed.UnknownVacancy -> missing(UNKNOWN)
    }

    override fun toString(): String = "ShowVacancyWithRequirementsProblems"

    private companion object {
        const val UNKNOWN = "This vacancy was not found."
    }
}
