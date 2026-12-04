package tallyvane.vacancies.contract.query

import tallyvane.vacancies.contract.model.VacancyView
import kotlin.uuid.Uuid

/**
 * The vacancies a person saved, for the modules that match, apply to, or prepare for them. It reads inside the
 * caller's transaction and opens none of its own.
 */
public interface VacancyQuery {
    /**
     * The vacancy with [vacancyId] when it belongs to [account], or null for another account's or a missing one.
     */
    public fun vacancyOf(account: Uuid, vacancyId: Uuid): VacancyView?

    /**
     * Every vacancy [account] saved.
     */
    public fun vacanciesOf(account: Uuid): List<VacancyView>
}
