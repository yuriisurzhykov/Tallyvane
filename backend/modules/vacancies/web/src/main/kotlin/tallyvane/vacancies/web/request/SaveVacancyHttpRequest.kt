package tallyvane.vacancies.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `POST /vacancies`: the vacancy text, or the one web address the vacancy is at.
 */
@Serializable
internal class SaveVacancyHttpRequest(val textOrLink: String)
