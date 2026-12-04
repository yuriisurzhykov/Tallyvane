package tallyvane.vacancies.application.port.storage

import tallyvane.vacancies.domain.vacancy.Vacancy
import tallyvane.vacancies.domain.vacancy.VacancyTextFingerprint
import kotlin.uuid.Uuid

/**
 * Where saved vacancies and their requirements are kept.
 *
 * Methods run inside the transaction of the use case or query that calls them and open none of their own.
 */
public interface VacancyRepository {
    /**
     * The vacancy with [id], or null when there is none.
     */
    public fun find(id: Uuid): Vacancy?

    /**
     * The vacancy of [account] whose text has [fingerprint], or null when the account has not saved that text.
     */
    public fun findByFingerprint(account: Uuid, fingerprint: VacancyTextFingerprint): Vacancy?

    /**
     * Every vacancy [account] saved.
     */
    public fun ofAccount(account: Uuid): List<Vacancy>

    /**
     * Keeps [vacancy]: a new one is inserted, and one that already exists gets its employer and requirements updated.
     * Its text never changes.
     */
    public fun save(vacancy: Vacancy)

    /**
     * Forgets every vacancy of [account], together with its requirements, and nothing else.
     */
    public fun eraseOf(account: Uuid)
}
