package tallyvane.nextstep.application.usecase.savesettings

import tallyvane.nextstep.application.model.naming.NextStepReminderNames
import tallyvane.nextstep.application.model.screen.NextStepReminderSettingsView
import tallyvane.nextstep.application.model.settings.NextStepReminderSettingsField
import tallyvane.nextstep.application.model.zone.ZoneCalendar
import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepository
import tallyvane.nextstep.domain.reminder.NextStepReminderChoice
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import kotlin.uuid.Uuid

/**
 * Stores the reminder settings a person chose.
 */
public interface SaveNextStepReminderSettingsUseCase : UseCase {
    /**
     * Stores the choice of [request] for its account. A word the platform does not know refuses the whole save, and
     * nothing is written.
     */
    public suspend fun save(request: SaveNextStepReminderSettingsRequest): SaveNextStepReminderSettingsOutcome

    /**
     * Reads the stored settings, applies the choice to them and stores the result, all in one transaction.
     */
    public class SaveNextStepReminderSettings(
        private val settings: NextStepReminderSettingsRepository,
        private val transactions: TransactionRunner,
        private val clock: Clock,
    ) : SaveNextStepReminderSettingsUseCase {
        private val names = NextStepReminderNames()
        private val calendar = ZoneCalendar()

        override suspend fun save(request: SaveNextStepReminderSettingsRequest): SaveNextStepReminderSettingsOutcome =
            transactions.inTransaction {
                val choice = choiceOf(request)
                if (choice == null) {
                    Verdict.Rollback(
                        SaveNextStepReminderSettingsOutcome.Failed.UnknownValue(unknownFieldOf(request)),
                    )
                } else {
                    Verdict.Commit(storedOutcome(request.account, choice))
                }
            }

        private fun choiceOf(request: SaveNextStepReminderSettingsRequest): NextStepReminderChoice? {
            val frequency = names.frequencyOf(request.frequency)
            val channel = names.channelOf(request.channel)
            val zone = calendar.zoneOf(request.zone)
            return if (frequency == null || channel == null || zone == null) {
                null
            } else {
                NextStepReminderChoice(frequency, channel, zone)
            }
        }

        /**
         * The first field whose word is unknown. Called only when [choiceOf] has refused the request, so the zone is
         * the field left when the two words before it are known.
         */
        private fun unknownFieldOf(request: SaveNextStepReminderSettingsRequest): NextStepReminderSettingsField = when {
            names.frequencyOf(request.frequency) == null -> NextStepReminderSettingsField.Frequency
            names.channelOf(request.channel) == null -> NextStepReminderSettingsField.Channel
            else -> NextStepReminderSettingsField.Zone
        }

        private fun storedOutcome(
            account: Uuid,
            choice: NextStepReminderChoice,
        ): SaveNextStepReminderSettingsOutcome.Saved {
            val current = settings.find(account) ?: NextStepReminderSettings.initial(account)
            val next = current.changed(choice, clock.now())
            settings.save(next)
            return SaveNextStepReminderSettingsOutcome.Saved(NextStepReminderSettingsView.of(next, true))
        }

        override fun toString(): String = "SaveNextStepReminderSettings"
    }
}
