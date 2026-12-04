package tallyvane.vacancymatching.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.vacancymatching.application.usecase.decline.DeclineUncoveredRequirementQuestionOutcome.Failed

/**
 * What each refusal to decline a requirement answers with: `404` for a requirement the comparison does not have.
 */
internal class DeclineUncoveredRequirementQuestionProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.UnknownRequirement -> missing(UNKNOWN_REQUIREMENT)
    }

    override fun toString(): String = "DeclineUncoveredRequirementQuestionProblems"

    private companion object {
        const val UNKNOWN_REQUIREMENT = "This requirement was not found."
    }
}
