package tallyvane.vacancies.application

import tallyvane.vacancies.application.port.storage.VacancyRepository
import tallyvane.vacancies.domain.vacancy.Vacancy
import tallyvane.vacancies.domain.vacancy.VacancyTextFingerprint
import kotlin.uuid.Uuid

/**
 * A [VacancyRepository] held in memory, for the tests of the use cases and of the routes over them.
 */
class VacancyRepositoryFake : VacancyRepository {
    private val kept = linkedMapOf<Uuid, Vacancy>()

    override fun find(id: Uuid): Vacancy? = kept[id]

    override fun findByFingerprint(account: Uuid, fingerprint: VacancyTextFingerprint): Vacancy? =
        kept.values.firstOrNull { it.isOf(account) && it.textFingerprint() == fingerprint }

    override fun ofAccount(account: Uuid): List<Vacancy> = kept.values.filter { it.isOf(account) }

    override fun save(vacancy: Vacancy) {
        kept[vacancy.id()] = vacancy
    }

    override fun eraseOf(account: Uuid) {
        kept.values.removeAll { it.isOf(account) }
    }

    override fun toString(): String = "VacancyRepositoryFake(${kept.size})"
}
