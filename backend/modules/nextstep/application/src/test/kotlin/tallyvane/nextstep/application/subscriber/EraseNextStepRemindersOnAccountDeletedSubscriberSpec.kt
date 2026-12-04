package tallyvane.nextstep.application.subscriber

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepositoryFake
import tallyvane.nextstep.application.port.storage.SentNextStepReminderRepositoryFake
import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import java.time.LocalDate
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val NOW: Instant = Instant.parse("2026-12-04T08:00:00Z")
private val TODAY: LocalDate = LocalDate.of(2026, 12, 4)

/**
 * Deleting an account erases its reminder settings and reminder records, and nobody else's.
 */
class EraseNextStepRemindersOnAccountDeletedSubscriberSpec : StringSpec() {
    private var settings = NextStepReminderSettingsRepositoryFake()
    private var sent = SentNextStepReminderRepositoryFake()
    private var subscriber = EraseNextStepRemindersOnAccountDeletedSubscriber(settings, sent)

    init {
        beforeTest {
            settings = NextStepReminderSettingsRepositoryFake()
            sent = SentNextStepReminderRepositoryFake()
            subscriber = EraseNextStepRemindersOnAccountDeletedSubscriber(settings, sent)
        }

        "forgets the settings and the reminder records of the deleted account and keeps the others" {
            settings.save(NextStepReminderSettings.initial(ADA))
            settings.save(NextStepReminderSettings.initial(GRACE))
            sent.claim(ADA, NextStepReminderKind.Question, TODAY)
            sent.claim(GRACE, NextStepReminderKind.Question, TODAY)

            subscriber.on(AccountDeleted(AccountId(ADA), NOW))

            settings.find(ADA) shouldBe null
            sent.lastSentOn(ADA, NextStepReminderKind.Question) shouldBe null
            settings.find(GRACE) shouldBe NextStepReminderSettings.initial(GRACE)
            sent.lastSentOn(GRACE, NextStepReminderKind.Question) shouldBe TODAY
        }
    }
}
