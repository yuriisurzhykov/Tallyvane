package tallyvane.vacancymatching.domain.comparison

import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import kotlin.uuid.Uuid

/**
 * The comparison of one vacancy with the experience of one account: a coverage per requirement, the stamp it was made
 * with, and whether the experience has changed since. Nothing outside this class reads its fields; state leaves
 * through [writeTo].
 *
 * Every change returns a new comparison and leaves this one as it was. A recomparison never forgets an answer the
 * person gave, and an outdated comparison stays outdated until it is compared again.
 */
@Suppress("TooManyFunctions") // The comparison has its acts and its value methods; each one is named where it is used.
public class VacancyExperienceComparison private constructor(
    private val key: ComparisonKey,
    private val stamp: ComparisonStamp,
    private val outdated: Boolean,
    private val coverages: List<RequirementCoverage>,
) {
    /**
     * Whether this comparison belongs to [account].
     */
    public fun isOf(account: Uuid): Boolean = key.account == account

    /**
     * Whether the experience has changed since this comparison was made.
     */
    public fun isOutdated(): Boolean = outdated

    /**
     * This comparison marked outdated. Its stamp is kept, so the next evaluation still compares with the old facts.
     */
    public fun markedOutdated(): VacancyExperienceComparison = VacancyExperienceComparison(key, stamp, true, coverages)

    /**
     * This comparison with [fresh] coverages replacing the ones of the same requirements, and the others unchanged.
     * Coverages of unknown requirements are added at the end. An answer is kept. A never-had coverage stays unless the
     * fresh one is present or partial with facts. The result is fresh and takes [newStamp].
     */
    public fun recomparedWith(
        fresh: List<RequirementCoverage>,
        newStamp: ComparisonStamp,
    ): VacancyExperienceComparison = VacancyExperienceComparison(key, newStamp, false, mergedAll(fresh))

    /**
     * This comparison with [fresh] coverages merged in by the rules of [recomparedWith], but with the outdated rule of
     * [answering]: an outdated comparison stays outdated and keeps its old stamp, and a fresh one takes [newStamp].
     */
    public fun reassessing(fresh: List<RequirementCoverage>, newStamp: ComparisonStamp): VacancyExperienceComparison =
        if (outdated) {
            VacancyExperienceComparison(key, stamp, true, mergedAll(fresh))
        } else {
            recomparedWith(fresh, newStamp)
        }

    /**
     * This comparison with [coverage] recorded as the answer of the person, or null when the requirement is unknown.
     * A never-had requirement stays never had, and is answered, unless [coverage] is present or partial with facts.
     * An outdated comparison stays outdated and keeps its old stamp; a fresh one takes [newStamp].
     */
    public fun answering(coverage: RequirementCoverage, newStamp: ComparisonStamp): VacancyExperienceComparison? =
        replacing(coverage.requirementId, newStamp) { existing ->
            if (keepsNeverHad(existing, coverage)) existing.declined() else existing.answeredAs(coverage)
        }

    /**
     * This comparison with the requirement [requirementId] declared never had, or null when it is unknown. The outdated
     * rule of [answering] applies.
     */
    public fun declining(requirementId: Uuid, newStamp: ComparisonStamp): VacancyExperienceComparison? =
        replacing(requirementId, newStamp) { it.declined() }

    /**
     * The coverage of the requirement [requirementId], or null when this comparison does not have it.
     */
    public fun coverageOf(requirementId: Uuid): RequirementCoverage? =
        coverages.firstOrNull { it.requirementId == requirementId }

    /**
     * How many required requirements still owe a question.
     */
    public fun openQuestionCount(): Int = requiredOnly().count { it.needsQuestion() }

    /**
     * How many required requirements are fully proven.
     */
    public fun requiredClosed(): Int = requiredOnly().count { it.isClosed() }

    /**
     * How many requirements are required by the vacancy.
     */
    public fun requiredTotal(): Int = requiredOnly().size

    /**
     * Hands the state of this comparison to [record], the comparison first and then each coverage by its position.
     */
    public fun writeTo(record: Record) {
        record.comparison(key, stamp, outdated)
        coverages.forEachIndexed { ordinal, coverage -> record.coverage(ordinal, coverage) }
    }

    private fun requiredOnly(): List<RequirementCoverage> =
        coverages.filter { it.priority == RequirementCoveragePriority.Required }

    private fun replacing(
        requirementId: Uuid,
        newStamp: ComparisonStamp,
        change: (RequirementCoverage) -> RequirementCoverage,
    ): VacancyExperienceComparison? {
        if (coverageOf(requirementId) == null) return null
        val changed = coverages.map { if (it.requirementId == requirementId) change(it) else it }
        val nextStamp = if (outdated) stamp else newStamp
        return VacancyExperienceComparison(key, nextStamp, outdated, changed)
    }

    private fun mergedAll(fresh: List<RequirementCoverage>): List<RequirementCoverage> =
        fresh.fold(coverages) { current, incoming -> mergedWith(current, incoming) }

    private fun mergedWith(
        current: List<RequirementCoverage>,
        incoming: RequirementCoverage,
    ): List<RequirementCoverage> {
        val index = current.indexOfFirst { it.requirementId == incoming.requirementId }
        return when {
            index < 0 -> current + incoming
            keepsNeverHad(current[index], incoming) -> current
            else -> current.mapIndexed { position, coverage ->
                if (position == index) current[index].refreshedWith(incoming) else coverage
            }
        }
    }

    private fun keepsNeverHad(existing: RequirementCoverage, incoming: RequirementCoverage): Boolean =
        existing.level == RequirementCoverageLevel.NeverHad && !proves(incoming)

    private fun proves(coverage: RequirementCoverage): Boolean =
        (coverage.level == RequirementCoverageLevel.Present || coverage.level == RequirementCoverageLevel.Partial) &&
            coverage.factIds.isNotEmpty()

    override fun equals(other: Any?): Boolean = other is VacancyExperienceComparison &&
        other.key == key &&
        other.stamp == stamp &&
        other.outdated == outdated &&
        other.coverages == coverages

    override fun hashCode(): Int = listOf(key, stamp, outdated, coverages).hashCode()

    override fun toString(): String = "VacancyExperienceComparison($key)"

    /**
     * Receives the state of a comparison from [VacancyExperienceComparison.writeTo].
     */
    public interface Record {
        /**
         * The key, the stamp and whether the comparison is outdated.
         */
        public fun comparison(key: ComparisonKey, stamp: ComparisonStamp, outdated: Boolean)

        /**
         * One coverage, with its position among the requirements of the vacancy.
         */
        public fun coverage(ordinal: Int, coverage: RequirementCoverage)
    }

    public companion object {
        /**
         * A fresh comparison, made with [coverages] at [stamp] and not outdated.
         */
        public fun compared(
            key: ComparisonKey,
            coverages: List<RequirementCoverage>,
            stamp: ComparisonStamp,
        ): VacancyExperienceComparison = VacancyExperienceComparison(key, stamp, false, coverages)

        /**
         * The comparison as it was stored, with its outdated flag and its coverages in their stored order.
         */
        public fun restore(
            key: ComparisonKey,
            stamp: ComparisonStamp,
            outdated: Boolean,
            coverages: List<RequirementCoverage>,
        ): VacancyExperienceComparison = VacancyExperienceComparison(key, stamp, outdated, coverages)
    }
}
