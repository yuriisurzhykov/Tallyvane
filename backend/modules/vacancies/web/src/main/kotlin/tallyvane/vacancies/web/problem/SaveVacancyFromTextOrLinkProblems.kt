package tallyvane.vacancies.web.problem

import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers
import tallyvane.vacancies.application.usecase.save.SaveVacancyFromTextOrLinkOutcome

/**
 * What each refusal to save a vacancy answers with: `400` for nothing given, `422` for a text that is too long or a
 * page that cannot be read.
 */
internal class SaveVacancyFromTextOrLinkProblems : Problems<SaveVacancyFromTextOrLinkOutcome.Failed> {
    override fun Answers.of(failure: SaveVacancyFromTextOrLinkOutcome.Failed): Problem = when (failure) {
        is SaveVacancyFromTextOrLinkOutcome.Failed.Empty -> malformed(EMPTY)
        is SaveVacancyFromTextOrLinkOutcome.Failed.TooLong -> invalid(emptyList(), TOO_LONG)
        is SaveVacancyFromTextOrLinkOutcome.Failed.PageUnreadable -> invalid(emptyList(), PAGE_UNREADABLE)
    }

    override fun toString(): String = "SaveVacancyFromTextOrLinkProblems"

    private companion object {
        const val EMPTY = "Paste a link or the text of the vacancy."
        const val TOO_LONG = "The text is too long. Paste only the vacancy itself."
        const val PAGE_UNREADABLE = "The page cannot be read. Paste the text of the vacancy."
    }
}
