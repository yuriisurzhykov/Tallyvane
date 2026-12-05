package tallyvane.resume.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.resume.application.usecase.download.DownloadResumeFileOutcome.Failed

/**
 * What each refusal to download a resume answers with. A resume of another person is not found, and a file that could
 * not be made or checked is answered as temporarily unavailable.
 */
internal class DownloadResumeFileProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.NotBuiltYet -> missing(NOT_BUILT_YET)
        is Failed.UnknownFormat -> invalid(emptyList(), UNKNOWN_FORMAT)
        is Failed.RenderingFailed -> unavailable(RENDERING_FAILED)
    }

    override fun toString(): String = "DownloadResumeFileProblems"

    private companion object {
        const val NOT_BUILT_YET = "There is no résumé for this vacancy yet."
        const val UNKNOWN_FORMAT = "This file format is not known."
        const val RENDERING_FAILED = "The file cannot be made right now. Try again later."
    }
}
