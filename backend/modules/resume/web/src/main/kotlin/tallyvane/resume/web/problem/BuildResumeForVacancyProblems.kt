package tallyvane.resume.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.resume.application.usecase.build.BuildResumeForVacancyOutcome.Failed

/**
 * What each refusal to build a resume answers with. Nothing the person has written is echoed back, and the model's
 * own failures say only that the resume cannot be written now.
 */
internal class BuildResumeForVacancyProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.UnknownVacancy -> missing(UNKNOWN_VACANCY)
        is Failed.NotCompared -> conflicting(NOT_COMPARED)
        is Failed.OpenQuestionsRemain -> conflicting(OPEN_QUESTIONS_REMAIN)
        is Failed.NothingToShow -> conflicting(NOTHING_TO_SHOW)
        is Failed.Frozen -> conflicting(FROZEN)
        is Failed.ModelUnavailable -> unavailable(MODEL_UNAVAILABLE)
        is Failed.BudgetSpent -> slowDown(BUDGET_SPENT)
    }

    override fun toString(): String = "BuildResumeForVacancyProblems"

    private companion object {
        const val UNKNOWN_VACANCY = "This vacancy was not found."
        const val NOT_COMPARED = "Compare this vacancy with your experience first."
        const val OPEN_QUESTIONS_REMAIN = "Answer the open questions about this vacancy first."
        const val NOTHING_TO_SHOW = "There is nothing in your experience to put in a résumé yet."
        const val FROZEN = "This résumé was sent and cannot be changed."
        const val MODEL_UNAVAILABLE = "The résumé cannot be written right now. Try again later."
        const val BUDGET_SPENT = "Today's limit is used up, try again tomorrow."
    }
}
