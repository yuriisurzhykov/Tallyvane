package tallyvane.experience.web.problem

import tallyvane.experience.application.usecase.showworkplaceentries.ShowWorkplaceExperienceEntriesOutcome.Failed
import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers

/**
 * What each refusal to show the words of a workplace answers with.
 */
internal class ShowWorkplaceExperienceEntriesProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.UnknownWorkplace -> missing("This workplace was not found.")
    }

    override fun toString(): String = "ShowWorkplaceExperienceEntriesProblems"
}
