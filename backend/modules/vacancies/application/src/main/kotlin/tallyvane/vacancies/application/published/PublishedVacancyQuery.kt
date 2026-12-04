package tallyvane.vacancies.application.published

import tallyvane.vacancies.application.model.VacancyWithRequirementsView
import tallyvane.vacancies.application.port.storage.VacancyRepository
import tallyvane.vacancies.contract.model.VacancyRequirementView
import tallyvane.vacancies.contract.model.VacancyView
import tallyvane.vacancies.contract.query.VacancyQuery
import tallyvane.vacancies.domain.vacancy.Vacancy
import kotlin.uuid.Uuid

/**
 * The vacancies of an account, for the modules that match, apply to, or prepare for them. It reads inside the
 * caller's transaction and opens none of its own.
 */
public class PublishedVacancyQuery(private val vacancies: VacancyRepository) : VacancyQuery {
    override fun vacancyOf(account: Uuid, vacancyId: Uuid): VacancyView? =
        vacancies.find(vacancyId)?.takeIf { it.isOf(account) }?.let { viewOf(it) }

    override fun vacanciesOf(account: Uuid): List<VacancyView> = vacancies.ofAccount(account).map { viewOf(it) }

    override fun toString(): String = "PublishedVacancyQuery"

    private fun viewOf(vacancy: Vacancy): VacancyView {
        val shown = VacancyWithRequirementsView.of(vacancy)
        return VacancyView(
            id = shown.id,
            company = shown.employer.company,
            position = shown.employer.position,
            link = shown.link,
            text = shown.text,
            addedAt = shown.addedAt,
            requirements = shown.requirements.map {
                VacancyRequirementView(it.id, it.phrase, it.start, it.end, it.summary, it.priority.key, it.skills)
            },
        )
    }
}
