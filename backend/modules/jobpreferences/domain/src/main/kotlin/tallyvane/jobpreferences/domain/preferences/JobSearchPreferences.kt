package tallyvane.jobpreferences.domain.preferences

import kotlin.uuid.Uuid

/**
 * The job a person is looking for: the yearly salary they want, in cents of a dollar, and the regions and the
 * positions they name. Kept and shown, and never used to pick a vacancy.
 *
 * [of] tidies the lists when they are first given. [restore] trusts what storage gives back, so a value read from
 * the database is the value that was saved.
 */
public class JobSearchPreferences private constructor(
    private val account: Uuid,
    private val salaryFromCents: Long?,
    private val regions: List<String>,
    private val positions: List<String>,
) {
    /**
     * Whether these preferences belong to [account].
     */
    public fun isOf(account: Uuid): Boolean = this.account == account

    /**
     * Every reason these preferences cannot be kept, each at most once per field; empty when they can.
     */
    public fun violations(): List<JobSearchPreferencesViolation> =
        salaryViolations() + listViolations(REGIONS_FIELD, regions) + listViolations(POSITIONS_FIELD, positions)

    /**
     * Tells [record] what these preferences hold: the account and the salary first, then each region and each
     * position in the order they were given.
     */
    public fun writeTo(record: Record) {
        record.preferences(account, salaryFromCents)
        regions.forEach(record::region)
        positions.forEach(record::position)
    }

    private fun salaryViolations(): List<JobSearchPreferencesViolation> =
        if (salaryFromCents == null || salaryFromCents in SALARY_RANGE_CENTS) {
            emptyList()
        } else {
            listOf(JobSearchPreferencesViolation(SALARY_FIELD, OUT_OF_RANGE))
        }

    private fun listViolations(field: String, items: List<String>): List<JobSearchPreferencesViolation> = buildList {
        if (items.size > MAX_ITEMS) add(JobSearchPreferencesViolation(field, TOO_MANY))
        if (items.any { it.length > MAX_ITEM_LENGTH }) add(JobSearchPreferencesViolation(field, TOO_LONG))
    }

    override fun equals(other: Any?): Boolean = other is JobSearchPreferences &&
        other.account == account &&
        other.salaryFromCents == salaryFromCents &&
        other.regions == regions &&
        other.positions == positions

    override fun hashCode(): Int = listOf(account, salaryFromCents, regions, positions).hashCode()

    override fun toString(): String = "JobSearchPreferences($account)"

    /**
     * Receives what [JobSearchPreferences.writeTo] tells, in its order.
     */
    public interface Record {
        public fun preferences(account: Uuid, salaryFromCents: Long?)

        public fun region(name: String)

        public fun position(name: String)
    }

    public companion object {
        /**
         * Preferences as a person gave them: blank items dropped, the rest trimmed, and a repeat of an earlier item
         * ignoring case dropped, so the first spelling and the order of the first appearance remain.
         */
        public fun of(account: Uuid, salaryFromCents: Long?, lists: JobSearchPreferenceLists): JobSearchPreferences =
            JobSearchPreferences(account, salaryFromCents, lists.regions.tidied(), lists.positions.tidied())

        /**
         * Preferences as storage holds them, with no change to the lists.
         */
        public fun restore(
            account: Uuid,
            salaryFromCents: Long?,
            lists: JobSearchPreferenceLists,
        ): JobSearchPreferences = JobSearchPreferences(account, salaryFromCents, lists.regions, lists.positions)

        private fun List<String>.tidied(): List<String> =
            map(String::trim).filter(String::isNotEmpty).distinctBy(String::lowercase)

        private const val REGIONS_FIELD = "regions"
        private const val POSITIONS_FIELD = "positions"
        private const val SALARY_FIELD = "salary_from_cents"
        private const val OUT_OF_RANGE = "out_of_range"
        private const val TOO_MANY = "too_many"
        private const val TOO_LONG = "too_long"
        private const val MAX_ITEMS = 20
        private const val MAX_ITEM_LENGTH = 100
        private const val MAX_SALARY_CENTS = 1_000_000_000L
        private val SALARY_RANGE_CENTS = 1L..MAX_SALARY_CENTS
    }
}
