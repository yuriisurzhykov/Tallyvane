package tallyvane.journal.application

import tallyvane.identity.contract.AccountId
import tallyvane.journal.application.port.Entries
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import kotlin.time.Duration.Companion.days

/**
 * A signed-in person asks how much happened on their account that is worth their attention, over the last
 * the last 30 days (ADR-083).
 *
 * Counts what the entries say is notable (`Entry.isNotable`), and reads only the account asked about. Reading
 * writes nothing.
 */
public interface ShowSecurityActivitySummaryUseCase : UseCase {
    /**
     * @param account The account whose summary is asked for; the edge takes it from who is asking.
     */
    public suspend fun summarize(account: AccountId): ShowSecurityActivitySummaryOutcome

    public class ShowSecurityActivitySummary(
        private val entries: Entries,
        private val transactions: TransactionRunner,
        private val clock: Clock,
    ) : ShowSecurityActivitySummaryUseCase {
        override suspend fun summarize(account: AccountId): ShowSecurityActivitySummaryOutcome =
            transactions.inTransaction {
                val from = clock.now() - DAYS.days
                val notable = entries.since(account.value, from).count { it.isNotable() }
                Verdict.Commit(ShowSecurityActivitySummaryOutcome.Summarized(notable, DAYS))
            }

        override fun toString(): String = "ShowSecurityActivitySummary(entries=$entries)"

        private companion object {
            /**
             * The length of the window the summary counts over.
             */
            const val DAYS = 30
        }
    }
}
