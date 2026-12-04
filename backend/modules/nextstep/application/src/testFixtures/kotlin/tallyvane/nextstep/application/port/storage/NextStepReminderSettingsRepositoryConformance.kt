package tallyvane.nextstep.application.port.storage

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.nextstep.domain.reminder.NextStepReminderChannel
import tallyvane.nextstep.domain.reminder.NextStepReminderChoice
import tallyvane.nextstep.domain.reminder.NextStepReminderFrequency
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import java.time.ZoneOffset
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val LINUS: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a3")
private val AT: Instant = Instant.parse("2026-12-04T08:00:00Z")
private val DAILY = NextStepReminderChoice(
    NextStepReminderFrequency.DailyAtNine,
    NextStepReminderChannel.Telegram,
    ZoneOffset.UTC,
)
private val QUIET = NextStepReminderChoice(
    NextStepReminderFrequency.OnlyWhenImportant,
    NextStepReminderChannel.InApp,
    ZoneOffset.ofHours(2),
)

/**
 * The behaviour every reminder settings repository shows. The in-memory fake and the Postgres adapter both pass it.
 */
abstract class NextStepReminderSettingsRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val settings: NextStepReminderSettingsRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    init {
        "gives back the settings that were saved" {
            val subject = fresh()
            val saved = NextStepReminderSettings.initial(ADA).changed(DAILY, AT)
            subject.inOwn { subject.settings.save(saved) }
            subject.inOwn { subject.settings.find(ADA) } shouldBe saved
        }

        "finds nothing for an account that never saved its settings" {
            val subject = fresh()
            subject.inOwn { subject.settings.find(GRACE) } shouldBe null
        }

        "keeps only the last settings saved for an account" {
            val subject = fresh()
            subject.inOwn { subject.settings.save(NextStepReminderSettings.initial(ADA)) }
            val latest = NextStepReminderSettings.initial(ADA).changed(QUIET, AT)
            subject.inOwn { subject.settings.save(latest) }
            subject.inOwn { subject.settings.find(ADA) } shouldBe latest
        }

        "pages the accounts in the order of their id, after the cursor" {
            val subject = fresh()
            listOf(ADA, GRACE, LINUS).forEach { account ->
                subject.inOwn { subject.settings.save(NextStepReminderSettings.initial(account)) }
            }
            val ordered = listOf(ADA, GRACE, LINUS).sorted()
            val first = subject.inOwn { subject.settings.page(null, 2) }
            val rest = subject.inOwn { subject.settings.page(ordered[1], 2) }
            first.map { it.isOf(ordered[0]) || it.isOf(ordered[1]) } shouldBe listOf(true, true)
            rest.map { it.isOf(ordered[2]) } shouldBe listOf(true)
        }

        "forgets the settings of one account and keeps the others" {
            val subject = fresh()
            subject.inOwn { subject.settings.save(NextStepReminderSettings.initial(ADA)) }
            subject.inOwn { subject.settings.save(NextStepReminderSettings.initial(GRACE)) }
            subject.inOwn { subject.settings.eraseOf(ADA) }
            subject.inOwn { subject.settings.find(ADA) } shouldBe null
            subject.inOwn { subject.settings.find(GRACE) } shouldBe NextStepReminderSettings.initial(GRACE)
        }
    }
}
