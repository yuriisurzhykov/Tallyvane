package tallyvane.nextstep.application.usecase.showhome

import tallyvane.nextstep.application.flow.NextStepFlow
import tallyvane.nextstep.application.model.reading.NextStepReminderSettingsReading
import tallyvane.nextstep.application.model.zone.ZoneCalendar
import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepository
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.uuid.Uuid

/**
 * Shows a person the one next step the home screen points at.
 */
public interface ShowHomeScreenNextStepUseCase : UseCase {
    /**
     * The step for [account]. Days are counted in [zone] when it names a zone the platform knows; otherwise in the zone
     * the person stored, and in UTC when they stored none. Nothing is written.
     */
    public suspend fun show(account: Uuid, zone: String?): ShowHomeScreenNextStepOutcome

    /**
     * Reads everything the step needs in one read-only transaction and picks the step from it.
     */
    public class ShowHomeScreenNextStep(
        private val flow: NextStepFlow,
        private val settings: NextStepReminderSettingsRepository,
        private val clock: Clock,
        private val transactions: TransactionRunner,
    ) : ShowHomeScreenNextStepUseCase {
        private val calendar = ZoneCalendar()

        override suspend fun show(account: Uuid, zone: String?): ShowHomeScreenNextStepOutcome =
            transactions.inTransaction {
                val now = clock.now()
                val step = flow.currentStepOf(account, now, zoneFor(account, zone))
                Verdict.Rollback(ShowHomeScreenNextStepOutcome.Shown(step))
            }

        private fun zoneFor(account: Uuid, requested: String?): ZoneId = calendar.zoneOf(requested)
            ?: settings.find(account)?.let { NextStepReminderSettingsReading.of(it).choice.zone }
            ?: ZoneOffset.UTC

        override fun toString(): String = "ShowHomeScreenNextStep"
    }
}
