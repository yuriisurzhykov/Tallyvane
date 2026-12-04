package tallyvane.experience.application.port.model

import tallyvane.experience.application.model.FollowUpQuestionOutcome
import tallyvane.experience.application.model.FollowUpQuestionRequest

/**
 * Puts a missing detail as one question, with the language model.
 *
 * Never called inside a transaction, because a model call takes seconds.
 */
public interface FollowUpQuestionWriter {
    /**
     * Asks the model for the question about the detail [request] names.
     */
    public suspend fun write(request: FollowUpQuestionRequest): FollowUpQuestionOutcome
}
