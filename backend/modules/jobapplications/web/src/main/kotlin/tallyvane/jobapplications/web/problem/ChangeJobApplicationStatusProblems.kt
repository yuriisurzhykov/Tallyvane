package tallyvane.jobapplications.web.problem

import tallyvane.jobapplications.application.usecase.status.ChangeJobApplicationStatusOutcome
import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers

/**
 * What each refusal to change a status answers with: `404` for an application not there, `422` for a status that is
 * none of the six.
 */
internal class ChangeJobApplicationStatusProblems : Problems<ChangeJobApplicationStatusOutcome.Failed> {
    override fun Answers.of(failure: ChangeJobApplicationStatusOutcome.Failed): Problem = when (failure) {
        is ChangeJobApplicationStatusOutcome.Failed.UnknownApplication -> missing(UNKNOWN)
        is ChangeJobApplicationStatusOutcome.Failed.UnknownStatus -> invalid(emptyList(), STATUS)
    }

    override fun toString(): String = "ChangeJobApplicationStatusProblems"

    private companion object {
        const val UNKNOWN = "This application was not found."
        const val STATUS = "This status is not known."
    }
}
