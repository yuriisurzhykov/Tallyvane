package tallyvane.vacancies.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * The JSON the spec `extract_vacancy_requirements@1` takes: the vacancy text as data, and the skill slugs the model may
 * credit.
 */
@Serializable
internal class VacancyExtractionModelInput(val text: String, val skills: List<String>)
