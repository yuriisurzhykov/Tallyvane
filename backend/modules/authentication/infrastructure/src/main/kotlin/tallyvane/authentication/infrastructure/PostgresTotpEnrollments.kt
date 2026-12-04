package tallyvane.authentication.infrastructure

import org.jetbrains.exposed.v1.core.TextColumnType
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.TransactionManager
import org.jetbrains.exposed.v1.jdbc.update
import tallyvane.authentication.application.port.TotpEnrollments
import tallyvane.authentication.domain.TotpEnrollment
import tallyvane.identity.contract.AccountId

/**
 * [TotpEnrollments] over the `authentication` schema in Postgres, with the seed sealed by [cipher].
 *
 * Runs inside the caller's transaction (ADR-052). [lock] reads `for update`, so a second request that
 * is about to change the same enrolment waits until the first commits (ADR-093).
 */
internal class PostgresTotpEnrollments(private val cipher: SecretCipher) : TotpEnrollments {
    override fun find(account: AccountId): TotpEnrollment? = read(account, locking = false)

    override fun lock(account: AccountId): TotpEnrollment? {
        takeTurnFor(account)
        return read(account, locking = true)
    }

    override fun keep(account: AccountId, enrollment: TotpEnrollment) {
        enrollment.writeTo { seed, standing, lastAcceptedStep, confirmedAt ->
            val sealed = cipher.seal(seed)
            val changed = TotpEnrollmentsTable.update({ TotpEnrollmentsTable.accountId eq account.value }) {
                it[sealedSeed] = sealed
                it[TotpEnrollmentsTable.standing] = standingWord(standing)
                it[TotpEnrollmentsTable.lastAcceptedStep] = lastAcceptedStep
                it[TotpEnrollmentsTable.confirmedAt] = confirmedAt
            }
            if (changed == 0) {
                TotpEnrollmentsTable.insert {
                    it[accountId] = account.value
                    it[sealedSeed] = sealed
                    it[TotpEnrollmentsTable.standing] = standingWord(standing)
                    it[TotpEnrollmentsTable.lastAcceptedStep] = lastAcceptedStep
                    it[TotpEnrollmentsTable.confirmedAt] = confirmedAt
                }
            }
        }
    }

    override fun forget(account: AccountId) {
        // The recovery codes go with the enrolment: their foreign key cascades.
        TotpEnrollmentsTable.deleteWhere { TotpEnrollmentsTable.accountId eq account.value }
    }

    override fun toString(): String = "PostgresTotpEnrollments(schema=authentication)"

    /**
     * Makes whoever is about to change this account's enrolment take turns, until the transaction ends.
     *
     * `for update` cannot lock a row that is not there yet, so two first-time requests would both find
     * nothing and then both insert; the advisory lock, named after the account, serialises them, and
     * the second one finds what the first made.
     */
    private fun takeTurnFor(account: AccountId) {
        TransactionManager.current().exec(
            "select pg_advisory_xact_lock(hashtext(?))",
            listOf(TextColumnType() to "authentication.totp_enrollments.${account.value}"),
        ) { }
    }

    private fun read(account: AccountId, locking: Boolean): TotpEnrollment? {
        val row = TotpEnrollmentsTable.selectAll()
            .where { TotpEnrollmentsTable.accountId eq account.value }
            .let { query -> if (locking) query.forUpdate() else query }
            .singleOrNull() ?: return null
        return TotpEnrollment.restore { record ->
            record.kept(
                cipher.open(row[TotpEnrollmentsTable.sealedSeed]),
                standingFrom(row[TotpEnrollmentsTable.standing]),
                row[TotpEnrollmentsTable.lastAcceptedStep],
                row[TotpEnrollmentsTable.confirmedAt],
            )
        }
    }

    private fun standingWord(standing: TotpEnrollment.Standing): String = when (standing) {
        TotpEnrollment.Standing.Pending -> "pending"
        TotpEnrollment.Standing.Active -> "active"
        TotpEnrollment.Standing.Retired -> "retired"
    }

    private fun standingFrom(word: String): TotpEnrollment.Standing =
        TotpEnrollment.Standing.entries.singleOrNull { standingWord(it) == word }
            ?: error(
                "The database holds the standing '$word', which the code does not know. A migration added " +
                    "a value without the code that reads it.",
            )
}
