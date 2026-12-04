package tallyvane.vacancies.web.response

import kotlinx.serialization.Serializable

/**
 * One requirement of a vacancy: the phrase as the vacancy text has it, where it stands there, and what it asks for.
 */
@Serializable
internal class VacancyRequirementHttpResponse(
    val id: String,
    val phrase: String,
    val start: Int,
    val end: Int,
    val summary: String,
    val priority: String,
)
