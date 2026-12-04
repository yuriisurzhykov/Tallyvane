package tallyvane.vacancies.application

import tallyvane.platform.kernel.UntrustedText
import tallyvane.vacancies.application.model.VacancyExtractionOutcome
import tallyvane.vacancies.application.port.model.VacancyRequirementExtractor
import kotlin.uuid.Uuid

/**
 * A [VacancyRequirementExtractor] that answers every call with one fixed [outcome] and records the texts it was asked
 * about, so a test can tell whether the model was asked at all.
 */
class VacancyRequirementExtractorFake(private val outcome: VacancyExtractionOutcome) : VacancyRequirementExtractor {
    private val asked = mutableListOf<String>()

    /**
     * The texts the model was asked about, in order.
     */
    val texts: List<String>
        get() = asked.toList()

    override suspend fun extract(text: UntrustedText, account: Uuid): VacancyExtractionOutcome {
        asked += text.cleaned()
        return outcome
    }

    override fun toString(): String = "VacancyRequirementExtractorFake"
}
