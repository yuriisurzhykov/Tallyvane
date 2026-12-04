package tallyvane.jobpreferences.web.problem

import tallyvane.jobpreferences.application.usecase.save.SaveJobSearchPreferencesOutcome
import tallyvane.platform.http.FieldError
import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers

/**
 * What each refusal to save job preferences answers with: `422`, naming each field that offends and why.
 */
internal class SaveJobSearchPreferencesProblems : Problems<SaveJobSearchPreferencesOutcome.Failed> {
    override fun Answers.of(failure: SaveJobSearchPreferencesOutcome.Failed): Problem = when (failure) {
        is SaveJobSearchPreferencesOutcome.Failed.InvalidFields -> invalid(
            failure.violations.map { FieldError(it.field, it.reason) },
            "Some job search preferences cannot be saved.",
        )
    }

    override fun toString(): String = "SaveJobSearchPreferencesProblems"
}
