package tallyvane.vacancymatching.application.model.reading

import tallyvane.vacancymatching.domain.comparison.ComparisonKey
import tallyvane.vacancymatching.domain.comparison.ComparisonStamp
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage

/**
 * The state of a comparison as the application reads it: its key, its stamp, whether it is outdated, and its coverages
 * in the order they were stored. It is the only way outside the domain to look into a comparison. Made by [of], which
 * lets the comparison write its state into the reading.
 */
public class VacancyExperienceComparisonReading private constructor() : VacancyExperienceComparison.Record {
    private val headers = mutableListOf<Header>()
    private val coverageList = mutableListOf<RequirementCoverage>()

    /**
     * The account and vacancy the comparison belongs to.
     */
    public val key: ComparisonKey get() = headerOrFail().key

    /**
     * The stamp the comparison was made with.
     */
    public val stamp: ComparisonStamp get() = headerOrFail().stamp

    /**
     * Whether the experience has changed since the comparison was made.
     */
    public val outdated: Boolean get() = headerOrFail().outdated

    /**
     * The coverages of the comparison, in the order they were stored.
     */
    public val coverages: List<RequirementCoverage> get() = coverageList.toList()

    override fun comparison(key: ComparisonKey, stamp: ComparisonStamp, outdated: Boolean) {
        headers += Header(key, stamp, outdated)
    }

    override fun coverage(ordinal: Int, coverage: RequirementCoverage) {
        coverageList += coverage
    }

    private fun headerOrFail(): Header =
        checkNotNull(headers.singleOrNull()) { "A reading is made from one comparison." }

    override fun toString(): String = "VacancyExperienceComparisonReading"

    private class Header(val key: ComparisonKey, val stamp: ComparisonStamp, val outdated: Boolean)

    public companion object {
        /**
         * The reading of [comparison], taken by letting the comparison write its state.
         */
        public fun of(comparison: VacancyExperienceComparison): VacancyExperienceComparisonReading =
            VacancyExperienceComparisonReading().also { comparison.writeTo(it) }
    }
}
