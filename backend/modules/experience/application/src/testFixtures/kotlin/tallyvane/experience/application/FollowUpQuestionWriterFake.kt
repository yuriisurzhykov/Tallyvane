package tallyvane.experience.application

import tallyvane.experience.application.model.FollowUpQuestionOutcome
import tallyvane.experience.application.model.FollowUpQuestionRequest
import tallyvane.experience.application.port.model.FollowUpQuestionWriter

/**
 * A [FollowUpQuestionWriter] that answers every call with the outcome last given to it and records what it was asked.
 */
class FollowUpQuestionWriterFake(private var outcome: FollowUpQuestionOutcome = FollowUpQuestionOutcome.Undecided()) :
    FollowUpQuestionWriter {
    private val asked = mutableListOf<FollowUpQuestionRequest>()

    /**
     * What the model was asked for, in order.
     */
    val requests: List<FollowUpQuestionRequest>
        get() = asked.toList()

    /**
     * Answers every later call with [outcome].
     */
    fun answers(outcome: FollowUpQuestionOutcome) {
        this.outcome = outcome
    }

    override suspend fun write(request: FollowUpQuestionRequest): FollowUpQuestionOutcome {
        asked += request
        return outcome
    }

    override fun toString(): String = "FollowUpQuestionWriterFake"
}
