package tallyvane.nextstep.application.usecase.showsettings

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.nextstep.application.model.screen.NextStepReminderSettingsView
import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepositoryFake
import tallyvane.nextstep.domain.reminder.NextStepReminderChannel
import tallyvane.nextstep.domain.reminder.NextStepReminderChoice
import tallyvane.nextstep.domain.reminder.NextStepReminderFrequency
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import tallyvane.platform.kernel.TransactionRunnerFake
import java.time.ZoneOffset
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val NOW: Instant = Instant.parse("2026-12-04T08:00:00Z")

/**
 * The reminder settings screen use case: the initial settings for a person who never saved, the stored ones otherwise.
 */
class ShowNextStepReminderSettingsSpec : StringSpec() {
    private var settings = NextStepReminderSettingsRepositoryFake()
    private var transactions = TransactionRunnerFake()
    private var useCase = ShowNextStepReminderSettingsUseCase.ShowNextStepReminderSettings(settings, transactions)

    init {
        beforeTest {
            settings = NextStepReminderSettingsRepositoryFake()
            transactions = TransactionRunnerFake()
            useCase = ShowNextStepReminderSettingsUseCase.ShowNextStepReminderSettings(settings, transactions)
        }

        "shows the initial settings, not saved, to a person who never saved any" {
            val outcome = useCase.show(ADA) as ShowNextStepReminderSettingsOutcome.Shown
            outcome.settings shouldBe NextStepReminderSettingsView.of(NextStepReminderSettings.initial(ADA), false)
        }

        "shows the stored settings as saved" {
            val stored = NextStepReminderSettings.initial(ADA).changed(
                NextStepReminderChoice(
                    NextStepReminderFrequency.DailyAtNine,
                    NextStepReminderChannel.Telegram,
                    ZoneOffset.UTC,
                ),
                NOW,
            )
            settings.save(stored)
            val outcome = useCase.show(ADA) as ShowNextStepReminderSettingsOutcome.Shown
            outcome.settings shouldBe NextStepReminderSettingsView.of(stored, true)
        }

        "reads inside one transaction and writes nothing" {
            useCase.show(ADA)
            transactions.endings shouldBe listOf(TransactionRunnerFake.Ending.RolledBack)
        }
    }
}
