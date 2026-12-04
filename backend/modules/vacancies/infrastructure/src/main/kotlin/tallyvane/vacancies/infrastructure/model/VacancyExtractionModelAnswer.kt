package tallyvane.vacancies.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * The JSON the spec answers with: the employer the text names, and the requirements it asks for.
 */
@Serializable
internal class VacancyExtractionModelAnswer(
    val company: String? = null,
    val position: String? = null,
    val requirements: List<VacancyRequirementModelAnswer> = emptyList(),
)
