package tallyvane.vacancies.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.vacancies.application.usecase.extract.ExtractVacancyRequirementsOutcome

/**
 * What each refusal to read requirements answers with: `404` for a vacancy not there, `422` for a text with no
 * requirement, `503` when the model is unavailable and `429` when the day's allowance is spent.
 */
internal class ExtractVacancyRequirementsProblems : Problems<ExtractVacancyRequirementsOutcome.Failed> {
    override fun Answers.of(failure: ExtractVacancyRequirementsOutcome.Failed): Problem = when (failure) {
        is ExtractVacancyRequirementsOutcome.Failed.UnknownVacancy -> missing(UNKNOWN)
        is ExtractVacancyRequirementsOutcome.Failed.NoRequirementsFound -> invalid(emptyList(), NONE)
        is ExtractVacancyRequirementsOutcome.Failed.ModelUnavailable -> unavailable(MODEL)
        is ExtractVacancyRequirementsOutcome.Failed.BudgetSpent -> slowDown(BUDGET)
    }

    override fun toString(): String = "ExtractVacancyRequirementsProblems"

    private companion object {
        const val UNKNOWN = "This vacancy was not found."
        const val NONE = "No requirements were found in this text. Check that it is a vacancy."
        const val MODEL = "The vacancy is saved, but it cannot be read right now. Try again later."
        const val BUDGET = "The vacancy is saved. Today's limit is used up, try again tomorrow."
    }
}
