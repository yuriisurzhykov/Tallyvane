package tallyvane.vacancies.web.response

import kotlinx.serialization.Serializable

/**
 * A saved vacancy as the person sees it: its text, the link it came from when it came from one, and its requirements.
 */
@Serializable
internal class VacancyHttpResponse(
    val id: String,
    val company: String? = null,
    val position: String? = null,
    val link: String? = null,
    val text: String,
    val addedAt: String,
    val requirements: List<VacancyRequirementHttpResponse>,
)
