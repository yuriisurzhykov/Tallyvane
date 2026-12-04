package tallyvane.nextstep.application.port.storage

import tallyvane.nextstep.application.model.reading.NextStepReminderSettingsReading
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import kotlin.uuid.Uuid

/**
 * An in-memory [NextStepReminderSettingsRepository] for the tests of the use cases.
 */
class NextStepReminderSettingsRepositoryFake : NextStepReminderSettingsRepository {
    private val kept = linkedMapOf<Uuid, NextStepReminderSettings>()

    override fun find(account: Uuid): NextStepReminderSettings? = kept[account]

    override fun save(settings: NextStepReminderSettings) {
        kept[NextStepReminderSettingsReading.of(settings).account] = settings
    }

    override fun page(after: Uuid?, limit: Int): List<NextStepReminderSettings> = kept.keys.sorted()
        .filter { after == null || it > after }
        .take(limit)
        .map { kept.getValue(it) }

    override fun eraseOf(account: Uuid) {
        kept.remove(account)
    }

    override fun toString(): String = "NextStepReminderSettingsRepositoryFake(${kept.size})"
}
