package tallyvane.nextstep.application.usecase.showsettings

import tallyvane.nextstep.application.model.screen.NextStepReminderSettingsView
import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepository
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import kotlin.uuid.Uuid

/**
 * Shows a person the reminder settings they have, or the initial ones when they have never saved any.
 */
public interface ShowNextStepReminderSettingsUseCase : UseCase {
    /**
     * The settings of [account]. Nothing is written.
     */
    public suspend fun show(account: Uuid): ShowNextStepReminderSettingsOutcome

    /**
     * Reads the stored settings in one read-only transaction.
     */
    public class ShowNextStepReminderSettings(
        private val settings: NextStepReminderSettingsRepository,
        private val transactions: TransactionRunner,
    ) : ShowNextStepReminderSettingsUseCase {
        override suspend fun show(account: Uuid): ShowNextStepReminderSettingsOutcome = transactions.inTransaction {
            val stored = settings.find(account)
            val view = NextStepReminderSettingsView.of(
                stored ?: NextStepReminderSettings.initial(account),
                stored != null,
            )
            Verdict.Rollback(ShowNextStepReminderSettingsOutcome.Shown(view))
        }

        override fun toString(): String = "ShowNextStepReminderSettings"
    }
}
