package tallyvane.experience.domain.workplace

import kotlin.uuid.Uuid

/**
 * One place a person worked at: the company, the position and the period, as far as they have said. Facts hang
 * on it.
 */
public class Workplace private constructor(
    private val id: Uuid,
    private val account: Uuid,
    private val company: String?,
    private val position: String?,
    private val period: WorkPeriod,
) {
    public fun id(): Uuid = id

    public fun isOf(account: Uuid): Boolean = this.account == account

    /**
     * Whether words naming [company] and [position] speak of this workplace. Case and extra spaces do not count,
     * and a blank name is no name. A position nobody named matches any position at the same company, and so does a
     * named position where this workplace has a company and no position yet.
     */
    public fun matches(company: String?, position: String?): Boolean {
        val namedCompany = comparable(company)
        val namedPosition = comparable(position)
        val named = namedCompany != null || namedPosition != null
        val ownPosition = comparable(this.position)
        val unfilled = ownPosition == null && namedCompany != null
        val samePosition = namedPosition == null || namedPosition == ownPosition || unfilled
        return named && namedCompany == comparable(this.company) && samePosition
    }

    /**
     * This workplace with its unknown parts taken from [other]. What is already known is never overwritten: the
     * person said it first.
     */
    public fun filledFrom(other: Workplace): Workplace =
        Workplace(id, account, company ?: other.company, position ?: other.position, period.filledFrom(other.period))

    public fun writeTo(record: Record) {
        record.workplace(id, account, company, position, period)
    }

    private fun comparable(name: String?): String? =
        name?.replace(BLANKS, " ")?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }

    override fun equals(other: Any?): Boolean = other is Workplace &&
        other.id == id &&
        other.account == account &&
        other.company == company &&
        other.position == position &&
        other.period == period

    override fun hashCode(): Int = listOf(id, account, company, position, period).hashCode()

    override fun toString(): String = "Workplace($id)"

    /**
     * Whoever keeps or shows a workplace.
     */
    public fun interface Record {
        @Suppress("LongParameterList") // A workplace has these parts, and a record is told all of them at once.
        public fun workplace(id: Uuid, account: Uuid, company: String?, position: String?, period: WorkPeriod)
    }

    public companion object {
        // `(?U)` so that a non-breaking space typed between two words is a blank like any other.
        private val BLANKS = Regex("""(?U)\s+""")

        /**
         * A workplace storage kept.
         */
        @Suppress("LongParameterList") // The parts of a workplace, as storage kept them.
        public fun restore(
            id: Uuid,
            account: Uuid,
            company: String?,
            position: String?,
            period: WorkPeriod,
        ): Workplace = Workplace(id, account, company, position, period)
    }
}
