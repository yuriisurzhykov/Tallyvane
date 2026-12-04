package tallyvane.experience.web.problem

import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsOutcome.Failed
import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers

/**
 * What each refusal to record words answers with. Where the model failed, the text says the words are saved.
 */
internal class RecordWorkExperienceFromWordsProblems : Problems<Failed> {
    override fun Answers.of(failure: Failed): Problem = when (failure) {
        is Failed.EmptyWords -> malformed("Say or type something about your work.")
        is Failed.TooLongWords -> invalid(emptyList(), "That is too long. Send it in parts.")
        is Failed.UnknownChannel -> invalid(emptyList(), "This way of sending words is not known.")
        is Failed.UnknownDetail -> invalid(emptyList(), "This question is not known.")
        is Failed.UnknownWorkplace -> missing("This workplace was not found.")
        is Failed.UnknownEntry -> missing("The story you are answering was not found.")
        is Failed.ModelUnavailable ->
            unavailable("Your words are saved, but they cannot be read right now. Try again later.")

        is Failed.BudgetSpent -> slowDown("Your words are saved. Today's limit is used up, try again tomorrow.")
    }

    override fun toString(): String = "RecordWorkExperienceFromWordsProblems"
}
