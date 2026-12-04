package tallyvane.vacancies.application.port.model

import tallyvane.platform.kernel.UntrustedText
import tallyvane.vacancies.application.model.VacancyExtractionOutcome
import kotlin.uuid.Uuid

/**
 * Reads the employer and the requirements out of a vacancy text, with the language model.
 *
 * Never called inside a transaction, because a model call takes seconds.
 */
public interface VacancyRequirementExtractor {
    /**
     * Asks the model about [text] for [account], and says what came back.
     */
    public suspend fun extract(text: UntrustedText, account: Uuid): VacancyExtractionOutcome
}
