package tallyvane.vacancies.web.response

import tallyvane.vacancies.application.model.VacancyWithRequirementsView

/**
 * Turns a vacancy view into the body the routes answer with.
 */
internal class VacancyHttpResponses {
    fun of(vacancy: VacancyWithRequirementsView): VacancyHttpResponse = VacancyHttpResponse(
        id = vacancy.id.toString(),
        company = vacancy.employer.company,
        position = vacancy.employer.position,
        link = vacancy.link,
        text = vacancy.text,
        addedAt = vacancy.addedAt.toString(),
        requirements = vacancy.requirements.map {
            VacancyRequirementHttpResponse(it.id.toString(), it.phrase, it.start, it.end, it.summary, it.priority.key)
        },
    )

    override fun toString(): String = "VacancyHttpResponses"
}
