package tallyvane.jobapplications.web.problem

import tallyvane.jobapplications.application.usecase.show.ShowJobApplicationDetailsOutcome
import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers

/**
 * What each refusal to show an application answers with: `404` when the account has no such application.
 */
internal class ShowJobApplicationDetailsProblems : Problems<ShowJobApplicationDetailsOutcome.Failed> {
    override fun Answers.of(failure: ShowJobApplicationDetailsOutcome.Failed): Problem = when (failure) {
        is ShowJobApplicationDetailsOutcome.Failed.UnknownApplication -> missing(UNKNOWN)
    }

    override fun toString(): String = "ShowJobApplicationDetailsProblems"

    private companion object {
        const val UNKNOWN = "This application was not found."
    }
}
