package tallyvane.nextstep.application.model.reading

import tallyvane.nextstep.domain.reminder.NextStepReminderChoice
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The stored settings of one account, read into the parts the use cases need: the account, the choice the person made,
 * the end of a pause if one runs, and the settings themselves for the due check. Reading goes through the record the
 * domain offers, so no use case reaches into the domain object.
 */
public class NextStepReminderSettingsReading private constructor(
    public val settings: NextStepReminderSettings,
    public val account: Uuid,
    public val choice: NextStepReminderChoice,
    public val pausedUntil: Instant?,
) {
    override fun equals(other: Any?): Boolean = other is NextStepReminderSettingsReading && other.settings == settings

    override fun hashCode(): Int = settings.hashCode()

    override fun toString(): String = "NextStepReminderSettingsReading($account)"

    public companion object {
        /**
         * Reads [settings] into its parts.
         */
        public fun of(settings: NextStepReminderSettings): NextStepReminderSettingsReading {
            val collector = Collector(settings)
            settings.writeTo(collector)
            return collector.readings.single()
        }

        private class Collector(private val settings: NextStepReminderSettings) : NextStepReminderSettings.Record {
            val readings = mutableListOf<NextStepReminderSettingsReading>()

            override fun reminder(account: Uuid, choice: NextStepReminderChoice, pausedUntil: Instant?) {
                readings += NextStepReminderSettingsReading(settings, account, choice, pausedUntil)
            }

            override fun toString(): String = "NextStepReminderSettingsReading.Collector"
        }
    }
}
