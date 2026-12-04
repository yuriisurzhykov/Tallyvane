package tallyvane.jobpreferences.application.usecase.save

import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferencesViolation
import tallyvane.platform.kernel.Failure

/**
 * What saving the job preferences answers: the preferences as they are kept, or the refusal and what offends.
 */
public sealed interface SaveJobSearchPreferencesOutcome {
    /**
     * The preferences were kept, tidied as they are now.
     */
    public class Saved(public val preferences: JobSearchPreferences) : SaveJobSearchPreferencesOutcome {
        override fun equals(other: Any?): Boolean = other is Saved && other.preferences == preferences

        override fun hashCode(): Int = preferences.hashCode()

        override fun toString(): String = "Saved($preferences)"
    }

    /**
     * The preferences were refused and nothing was written.
     */
    public sealed interface Failed :
        SaveJobSearchPreferencesOutcome,
        Failure {
        /**
         * Some fields are out of range or too large; [violations] names each of them.
         */
        public class InvalidFields(public val violations: List<JobSearchPreferencesViolation>) : Failed {
            override fun equals(other: Any?): Boolean = other is InvalidFields && other.violations == violations

            override fun hashCode(): Int = violations.hashCode()

            override fun toString(): String = "InvalidFields(${violations.size})"
        }
    }
}
