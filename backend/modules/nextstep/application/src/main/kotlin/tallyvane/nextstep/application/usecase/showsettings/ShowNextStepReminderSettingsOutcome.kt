package tallyvane.nextstep.application.usecase.showsettings

import tallyvane.nextstep.application.model.screen.NextStepReminderSettingsView

/**
 * What asking for the reminder settings answers: the settings as the screen shows them.
 */
public sealed interface ShowNextStepReminderSettingsOutcome {
    /**
     * The settings of the account, or the initial ones when the account has never saved any.
     */
    public class Shown(public val settings: NextStepReminderSettingsView) : ShowNextStepReminderSettingsOutcome {
        override fun equals(other: Any?): Boolean = other is Shown && other.settings == settings

        override fun hashCode(): Int = settings.hashCode()

        override fun toString(): String = "Shown($settings)"
    }
}
