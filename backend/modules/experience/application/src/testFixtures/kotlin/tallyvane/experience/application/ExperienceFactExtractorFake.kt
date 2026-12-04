package tallyvane.experience.application

import tallyvane.experience.application.model.ExperienceCorrectionRequest
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.ExperienceExtractionRequest
import tallyvane.experience.application.port.model.ExperienceFactExtractor

/**
 * An [ExperienceFactExtractor] that answers every call with the outcome last given to it and records what it was
 * asked, so a test can tell whether the model was asked at all.
 */
class ExperienceFactExtractorFake(
    private var outcome: ExperienceExtractionOutcome = ExperienceExtractionOutcome.Unavailable(),
) : ExperienceFactExtractor {
    private val asked = mutableListOf<ExperienceExtractionRequest>()
    private val corrected = mutableListOf<ExperienceCorrectionRequest>()
    private var meanwhile: () -> Unit = {}

    /**
     * What the model was asked to read, in order.
     */
    val requests: List<ExperienceExtractionRequest>
        get() = asked.toList()

    /**
     * What the model was asked to correct, in order.
     */
    val corrections: List<ExperienceCorrectionRequest>
        get() = corrected.toList()

    /**
     * Answers every later call with [outcome].
     */
    fun answers(outcome: ExperienceExtractionOutcome) {
        this.outcome = outcome
    }

    /**
     * Runs [change] while the model is being asked, as another request would.
     */
    fun whileAsked(change: () -> Unit) {
        meanwhile = change
    }

    override suspend fun extract(request: ExperienceExtractionRequest): ExperienceExtractionOutcome {
        asked += request
        meanwhile()
        return outcome
    }

    override suspend fun extractCorrection(request: ExperienceCorrectionRequest): ExperienceExtractionOutcome {
        corrected += request
        meanwhile()
        return outcome
    }

    override fun toString(): String = "ExperienceFactExtractorFake"
}
