package tallyvane.jobpreferences.application.usecase.show

import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences

/**
 * What asking for the job preferences answers. Asking never fails: an account that saved nothing sees empty ones.
 */
public sealed interface ShowJobSearchPreferencesOutcome {
    /**
     * The preferences as they are kept, or empty ones when nothing was saved.
     */
    public class Shown(public val preferences: JobSearchPreferences) : ShowJobSearchPreferencesOutcome {
        override fun equals(other: Any?): Boolean = other is Shown && other.preferences == preferences

        override fun hashCode(): Int = preferences.hashCode()

        override fun toString(): String = "Shown($preferences)"
    }
}
