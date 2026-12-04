package tallyvane.nextstep.application.usecase.savesettings

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.nextstep.application.model.screen.NextStepReminderSettingsView
import tallyvane.nextstep.application.model.settings.NextStepReminderSettingsField
import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepositoryFake
import tallyvane.nextstep.domain.reminder.NextStepReminderChannel
import tallyvane.nextstep.domain.reminder.NextStepReminderChoice
import tallyvane.nextstep.domain.reminder.NextStepReminderFrequency
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.TransactionRunnerFake
import java.time.ZoneId
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val NOW: Instant = Instant.parse("2026-12-04T08:00:00Z")
private val KYIV: ZoneId = ZoneId.of("Europe/Kyiv")

/**
 * The reminder settings save use case: the choice is stored, a word the platform does not know refuses the save, and a
 * pause keeps the frequency from before it.
 */
class SaveNextStepReminderSettingsSpec : StringSpec() {
    private var settings = NextStepReminderSettingsRepositoryFake()
    private var transactions = TransactionRunnerFake()
    private var useCase = saveUseCase()

    init {
        beforeTest {
            settings = NextStepReminderSettingsRepositoryFake()
            transactions = TransactionRunnerFake()
            useCase = saveUseCase()
        }

        "stores the choice and answers it as saved" {
            val outcome = useCase.save(request("daily_at_nine", "telegram", "Europe/Kyiv"))
            val expected = NextStepReminderSettings.initial(ADA).changed(
                NextStepReminderChoice(NextStepReminderFrequency.DailyAtNine, NextStepReminderChannel.Telegram, KYIV),
                NOW,
            )
            outcome shouldBe SaveNextStepReminderSettingsOutcome.Saved(NextStepReminderSettingsView.of(expected, true))
            settings.find(ADA) shouldBe expected
            transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 1
        }

        "refuses an unknown frequency and writes nothing" {
            val outcome = useCase.save(request("weekly", "in_app", "UTC"))
            outcome shouldBe unknown(NextStepReminderSettingsField.Frequency)
            settings.find(ADA) shouldBe null
            transactions.endings shouldBe listOf(TransactionRunnerFake.Ending.RolledBack)
        }

        "refuses an unknown channel and writes nothing" {
            val outcome = useCase.save(request("daily_at_nine", "sms", "UTC"))
            outcome shouldBe unknown(NextStepReminderSettingsField.Channel)
            settings.find(ADA) shouldBe null
        }

        "refuses a zone the platform does not know and writes nothing" {
            val outcome = useCase.save(request("daily_at_nine", "in_app", "Mars/Olympus"))
            outcome shouldBe unknown(NextStepReminderSettingsField.Zone)
            settings.find(ADA) shouldBe null
        }

        "keeps the frequency from before a pause and sets the end of the pause" {
            useCase.save(request("daily_at_nine", "in_app", "UTC"))
            val outcome = useCase.save(request("paused_for_a_week", "in_app", "UTC"))
            val paused = outcome as SaveNextStepReminderSettingsOutcome.Saved
            paused.settings.choice.frequency shouldBe NextStepReminderFrequency.DailyAtNine
            paused.settings.pausedUntil shouldBe NOW + 7.days
        }
    }

    private fun saveUseCase(): SaveNextStepReminderSettingsUseCase.SaveNextStepReminderSettings =
        SaveNextStepReminderSettingsUseCase.SaveNextStepReminderSettings(settings, transactions, ClockFake(NOW))

    private fun request(frequency: String, channel: String, zone: String): SaveNextStepReminderSettingsRequest =
        SaveNextStepReminderSettingsRequest(ADA, frequency, channel, zone)

    private fun unknown(field: NextStepReminderSettingsField): SaveNextStepReminderSettingsOutcome =
        SaveNextStepReminderSettingsOutcome.Failed.UnknownValue(field)
}
