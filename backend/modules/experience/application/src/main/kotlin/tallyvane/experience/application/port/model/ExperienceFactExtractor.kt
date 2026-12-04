package tallyvane.experience.application.port.model

import tallyvane.experience.application.model.ExperienceCorrectionRequest
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.ExperienceExtractionRequest

/**
 * Reads the workplaces and facts out of a person's words, with the language model.
 *
 * Never called inside a transaction, because a model call takes seconds.
 */
public interface ExperienceFactExtractor {
    /**
     * Asks the model what the words of [request] say.
     */
    public suspend fun extract(request: ExperienceExtractionRequest): ExperienceExtractionOutcome

    /**
     * Asks the model how the words of [request] correct the fact it names.
     */
    public suspend fun extractCorrection(request: ExperienceCorrectionRequest): ExperienceExtractionOutcome
}
