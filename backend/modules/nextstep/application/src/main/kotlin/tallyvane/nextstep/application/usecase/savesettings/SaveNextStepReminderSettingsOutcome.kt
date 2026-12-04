package tallyvane.nextstep.application.usecase.savesettings

import tallyvane.nextstep.application.model.screen.NextStepReminderSettingsView
import tallyvane.nextstep.application.model.settings.NextStepReminderSettingsField
import tallyvane.platform.kernel.Failure

/**
 * What saving the reminder settings answers: the settings as stored, or the field whose word is unknown.
 */
public sealed interface SaveNextStepReminderSettingsOutcome {
    /**
     * The settings were stored; the screen shows them as saved.
     */
    public class Saved(public val settings: NextStepReminderSettingsView) : SaveNextStepReminderSettingsOutcome {
        override fun equals(other: Any?): Boolean = other is Saved && other.settings == settings

        override fun hashCode(): Int = settings.hashCode()

        override fun toString(): String = "Saved($settings)"
    }

    /**
     * Nothing was stored.
     */
    public sealed interface Failed :
        SaveNextStepReminderSettingsOutcome,
        Failure {
        /**
         * The word sent for [field] is one the platform does not know.
         */
        public class UnknownValue(public val field: NextStepReminderSettingsField) : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownValue && other.field == field

            override fun hashCode(): Int = field.hashCode()

            override fun toString(): String = "Failed.UnknownValue($field)"
        }
    }
}
