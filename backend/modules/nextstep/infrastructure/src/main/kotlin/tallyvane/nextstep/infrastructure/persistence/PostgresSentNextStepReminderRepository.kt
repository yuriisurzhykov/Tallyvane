package tallyvane.nextstep.infrastructure.persistence

import org.jetbrains.exposed.v1.core.IColumnType
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.statements.StatementType
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.TransactionManager
import tallyvane.nextstep.application.port.storage.SentNextStepReminderRepository
import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import tallyvane.nextstep.infrastructure.persistence.row.NextStepReminderStoredWords
import tallyvane.nextstep.infrastructure.persistence.table.SentNextStepReminderTable
import java.time.LocalDate
import kotlin.uuid.Uuid

/**
 * [SentNextStepReminderRepository] over the `nextstep` schema, inside the caller's transaction.
 *
 * Every read, claim and erase names the account. A claim is one statement that inserts the day and does nothing when
 * the same kind of reminder already holds it, so two sweeps at once cannot both send. The primary key is what decides
 * which one wins: nothing reads first and writes second.
 */
internal class PostgresSentNextStepReminderRepository : SentNextStepReminderRepository {
    private val words = NextStepReminderStoredWords()

    override fun lastSentOn(account: Uuid, kind: NextStepReminderKind): LocalDate? = SentNextStepReminderTable
        .selectAll()
        .where {
            (SentNextStepReminderTable.accountId eq account) and
                (SentNextStepReminderTable.kind eq words.kindWord(kind))
        }
        .orderBy(SentNextStepReminderTable.day, SortOrder.DESC)
        .limit(1)
        .firstOrNull()
        ?.let { LocalDate.parse(it[SentNextStepReminderTable.day]) }

    override fun claim(account: Uuid, kind: NextStepReminderKind, day: LocalDate): Boolean {
        val inserted = TransactionManager.current().exec(
            CLAIM,
            listOf<Pair<IColumnType<*>, Any?>>(
                SentNextStepReminderTable.accountId.columnType to account,
                SentNextStepReminderTable.kind.columnType to words.kindWord(kind),
                SentNextStepReminderTable.day.columnType to day.toString(),
            ),
            // `returning` makes it a query to the driver, whatever word the statement starts with.
            StatementType.SELECT,
        ) { rows -> rows.next() }
        return inserted == true
    }

    override fun eraseOf(account: Uuid) {
        SentNextStepReminderTable.deleteWhere { accountId eq account }
    }

    override fun toString(): String = "PostgresSentNextStepReminderRepository(schema=nextstep)"

    private companion object {
        const val CLAIM = """
            insert into nextstep.sent_reminders (account_id, kind, day)
            values (?, ?, ?)
            on conflict (account_id, kind, day) do nothing
            returning account_id
        """
    }
}
