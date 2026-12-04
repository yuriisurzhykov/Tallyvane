package tallyvane.nextstep.application.model.screen

import tallyvane.nextstep.application.model.reading.NextStepReminderSettingsReading
import tallyvane.nextstep.domain.reminder.NextStepReminderChoice
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import kotlin.time.Instant

/**
 * The reminder settings as the settings screen shows them. [saved] is false while the person has never saved the
 * settings: the screen then says that reminders are not switched on yet, and shows the initial choice.
 */
public class NextStepReminderSettingsView(
    public val choice: NextStepReminderChoice,
    public val pausedUntil: Instant?,
    public val saved: Boolean,
) {
    override fun equals(other: Any?): Boolean = other is NextStepReminderSettingsView &&
        other.choice == choice &&
        other.pausedUntil == pausedUntil &&
        other.saved == saved

    override fun hashCode(): Int = listOf(choice, pausedUntil, saved).hashCode()

    override fun toString(): String =
        "NextStepReminderSettingsView(frequency=${choice.frequency}, channel=${choice.channel}, " +
            "zone=${choice.zone}, pausedUntil=$pausedUntil, saved=$saved)"

    public companion object {
        /**
         * The screen view of [settings], which [saved] says the person has stored or not.
         */
        public fun of(settings: NextStepReminderSettings, saved: Boolean): NextStepReminderSettingsView {
            val reading = NextStepReminderSettingsReading.of(settings)
            return NextStepReminderSettingsView(reading.choice, reading.pausedUntil, saved)
        }
    }
}
