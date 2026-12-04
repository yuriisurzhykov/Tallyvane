package tallyvane.vacancymatching.application.port.storage

import tallyvane.vacancymatching.application.model.reading.VacancyExperienceComparisonReading
import tallyvane.vacancymatching.domain.comparison.ComparisonKey
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import kotlin.uuid.Uuid

/**
 * An in-memory [VacancyExperienceComparisonRepository] for the tests of the use cases.
 */
class VacancyExperienceComparisonRepositoryFake : VacancyExperienceComparisonRepository {
    private val kept = linkedMapOf<ComparisonKey, VacancyExperienceComparison>()

    override fun find(account: Uuid, vacancyId: Uuid): VacancyExperienceComparison? =
        kept[ComparisonKey(account, vacancyId)]

    override fun ofAccount(account: Uuid): List<VacancyExperienceComparison> = kept.values.filter { it.isOf(account) }

    override fun save(comparison: VacancyExperienceComparison) {
        kept[VacancyExperienceComparisonReading.of(comparison).key] = comparison
    }

    override fun markOutdatedOf(account: Uuid, newRevision: Long) {
        kept.replaceAll { _, comparison ->
            val revision = VacancyExperienceComparisonReading.of(comparison).stamp.experienceRevision
            if (comparison.isOf(account) && revision < newRevision) comparison.markedOutdated() else comparison
        }
    }

    override fun eraseOf(account: Uuid) {
        kept.values.removeAll { it.isOf(account) }
    }

    override fun toString(): String = "VacancyExperienceComparisonRepositoryFake(${kept.size})"
}
