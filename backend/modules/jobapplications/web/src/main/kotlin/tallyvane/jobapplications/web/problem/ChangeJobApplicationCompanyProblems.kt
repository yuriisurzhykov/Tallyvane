package tallyvane.jobapplications.web.problem

import tallyvane.jobapplications.application.usecase.company.ChangeJobApplicationCompanyOutcome
import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers

/**
 * What each refusal to type a company answers with: `404` for an application not there, `422` for a name too long.
 */
internal class ChangeJobApplicationCompanyProblems : Problems<ChangeJobApplicationCompanyOutcome.Failed> {
    override fun Answers.of(failure: ChangeJobApplicationCompanyOutcome.Failed): Problem = when (failure) {
        is ChangeJobApplicationCompanyOutcome.Failed.UnknownApplication -> missing(UNKNOWN)
        is ChangeJobApplicationCompanyOutcome.Failed.TooLongCompanyName -> invalid(emptyList(), TOO_LONG)
    }

    override fun toString(): String = "ChangeJobApplicationCompanyProblems"

    private companion object {
        const val UNKNOWN = "This application was not found."
        const val TOO_LONG = "This company name is too long."
    }
}
