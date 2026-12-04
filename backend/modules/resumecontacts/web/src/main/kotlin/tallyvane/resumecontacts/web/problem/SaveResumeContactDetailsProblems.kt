package tallyvane.resumecontacts.web.problem

import tallyvane.platform.http.FieldError
import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsOutcome
import tallyvane.resumecontacts.domain.details.ResumeContactDetailsViolation

/**
 * What each refusal to save contact details answers with: `422`, naming each field that offends and why. When the
 * phone number is among them, the sentence says so, since the person typed one number and needs to know which.
 */
internal class SaveResumeContactDetailsProblems : Problems<SaveResumeContactDetailsOutcome.Failed> {
    override fun Answers.of(failure: SaveResumeContactDetailsOutcome.Failed): Problem = when (failure) {
        is SaveResumeContactDetailsOutcome.Failed.InvalidFields -> invalid(
            failure.violations.map { FieldError(it.field, it.reason) },
            detailOf(failure.violations),
        )
    }

    private fun detailOf(violations: List<ResumeContactDetailsViolation>): String =
        if (violations.any { it.field == PHONE_FIELD }) PHONE_CANNOT_BE_READ else CORRECT_MARKED_FIELDS

    override fun toString(): String = "SaveResumeContactDetailsProblems"

    private companion object {
        const val PHONE_FIELD = "phone"
        const val PHONE_CANNOT_BE_READ = "This phone number cannot be read."
        const val CORRECT_MARKED_FIELDS = "Correct the marked fields."
    }
}
