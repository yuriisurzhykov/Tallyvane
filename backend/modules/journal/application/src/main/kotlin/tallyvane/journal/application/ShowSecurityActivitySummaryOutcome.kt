package tallyvane.journal.application

/**
 * How asking for the activity summary of an account ended. There is no way to fail: an account with no entries
 * simply has none to count.
 */
public sealed interface ShowSecurityActivitySummaryOutcome {
    /**
     * How many notable entries the account had in the last [days] days.
     */
    public class Summarized(public val notableCount: Int, public val days: Int) : ShowSecurityActivitySummaryOutcome {
        override fun equals(other: Any?): Boolean =
            other is Summarized && other.notableCount == notableCount && other.days == days

        override fun hashCode(): Int = listOf(notableCount, days).hashCode()

        override fun toString(): String = "Summarized(notable=$notableCount, days=$days)"
    }
}
