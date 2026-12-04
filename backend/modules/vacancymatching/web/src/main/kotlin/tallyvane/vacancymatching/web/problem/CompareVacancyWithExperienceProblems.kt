package tallyvane.vacancymatching.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceOutcome.Failed

/**
 * What each refusal to compare a vacancy answers with. A vacancy that is not the person's is unknown, and a model
 * that fails or a spent day's allowance is answered the same way for every vacancy.
 */
internal class CompareVacancyWithExperienceProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.UnknownVacancy -> missing(UNKNOWN_VACANCY)
        is Failed.NoRequirements -> conflicting(NO_REQUIREMENTS)
        is Failed.NoExperience -> conflicting(NO_EXPERIENCE)
        is Failed.ModelUnavailable -> unavailable(MODEL_UNAVAILABLE)
        is Failed.BudgetSpent -> slowDown(BUDGET_SPENT)
    }

    override fun toString(): String = "CompareVacancyWithExperienceProblems"

    private companion object {
        const val UNKNOWN_VACANCY = "This vacancy was not found."
        const val NO_REQUIREMENTS = "Read the requirements of this vacancy first."
        const val NO_EXPERIENCE = "Tell about your work first."
        const val MODEL_UNAVAILABLE = "The comparison cannot be made right now. Try again later."
        const val BUDGET_SPENT = "Today's limit is used up, try again tomorrow."
    }
}
