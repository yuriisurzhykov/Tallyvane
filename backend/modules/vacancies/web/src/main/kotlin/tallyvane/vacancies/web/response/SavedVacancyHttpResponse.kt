package tallyvane.vacancies.web.response

import kotlinx.serialization.Serializable

/**
 * The answer to saving a vacancy: the vacancy's identifier, and whether the same text was already saved.
 */
@Serializable
internal class SavedVacancyHttpResponse(val vacancyId: String, val alreadySaved: Boolean)
