package tallyvane.experience.application.model

/**
 * What the model answered when asked for a follow-up question.
 */
public sealed interface FollowUpQuestionOutcome {
    /**
     * The question to ask, in the language of the words.
     */
    public class Question(public val text: String) : FollowUpQuestionOutcome {
        override fun equals(other: Any?): Boolean = other is Question && other.text == text

        override fun hashCode(): Int = text.hashCode()

        override fun toString(): String = "FollowUpQuestionOutcome.Question(${text.length} characters)"
    }

    /**
     * The words leave nothing to ask about: the thread is closed.
     */
    public class NothingToAsk : FollowUpQuestionOutcome {
        override fun equals(other: Any?): Boolean = other is NothingToAsk

        override fun hashCode(): Int = NothingToAsk::class.hashCode()

        override fun toString(): String = "FollowUpQuestionOutcome.NothingToAsk"
    }

    /**
     * The model does not know what to ask, or could not be asked: the prepared question is shown instead.
     */
    public class Undecided : FollowUpQuestionOutcome {
        override fun equals(other: Any?): Boolean = other is Undecided

        override fun hashCode(): Int = Undecided::class.hashCode()

        override fun toString(): String = "FollowUpQuestionOutcome.Undecided"
    }
}
