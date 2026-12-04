package tallyvane.resumecontacts.web.problem

import tallyvane.platform.http.FieldError
import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsOutcome

/**
 * What each refusal to save contact details answers with: `422`, naming each field that offends and why.
 */
internal class SaveResumeContactDetailsProblems : Problems<SaveResumeContactDetailsOutcome.Failed> {
    override fun Answers.of(failure: SaveResumeContactDetailsOutcome.Failed): Problem = when (failure) {
        is SaveResumeContactDetailsOutcome.Failed.InvalidFields -> invalid(
            failure.violations.map { FieldError(it.field, it.reason) },
            "Correct the marked fields.",
        )
    }

    override fun toString(): String = "SaveResumeContactDetailsProblems"
}
