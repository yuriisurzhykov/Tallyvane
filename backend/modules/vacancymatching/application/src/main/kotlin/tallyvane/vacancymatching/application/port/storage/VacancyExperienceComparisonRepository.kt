package tallyvane.vacancymatching.application.port.storage

import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import kotlin.uuid.Uuid

/**
 * Where the comparisons of vacancies with people's experience are kept.
 *
 * Every method works on the comparisons of one account only. Methods run inside the transaction of whoever calls them
 * and open none of their own.
 */
public interface VacancyExperienceComparisonRepository {
    /**
     * The comparison of [account] with the vacancy [vacancyId], or null when there is none.
     */
    public fun find(account: Uuid, vacancyId: Uuid): VacancyExperienceComparison?

    /**
     * Every comparison of [account], in no particular order.
     */
    public fun ofAccount(account: Uuid): List<VacancyExperienceComparison>

    /**
     * Keeps [comparison] in place of the one of the same account and vacancy, if there is one.
     */
    public fun save(comparison: VacancyExperienceComparison)

    /**
     * Marks outdated the comparisons of [account] made at an experience revision smaller than [newRevision].
     * Comparisons of other accounts stay as they are.
     */
    public fun markOutdatedOf(account: Uuid, newRevision: Long)

    /**
     * Forgets the comparisons of [account] and nothing else.
     */
    public fun eraseOf(account: Uuid)
}
