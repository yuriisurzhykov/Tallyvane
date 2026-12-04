package tallyvane.experience.application.usecase.showworkplaceentries

import tallyvane.experience.application.model.ExperienceEntryTextView
import tallyvane.platform.kernel.Failure

/**
 * What asking for the words behind a workplace answers: the entries, or the refusal.
 */
public sealed interface ShowWorkplaceExperienceEntriesOutcome {
    /**
     * The entries the facts of the workplace quote.
     */
    public class Shown(public val entries: List<ExperienceEntryTextView>) : ShowWorkplaceExperienceEntriesOutcome {
        override fun equals(other: Any?): Boolean = other is Shown && other.entries == entries

        override fun hashCode(): Int = entries.hashCode()

        override fun toString(): String = "Shown(${entries.size})"
    }

    /**
     * Nothing is shown.
     */
    public sealed interface Failed :
        ShowWorkplaceExperienceEntriesOutcome,
        Failure {
        /**
         * There is no such workplace of the account.
         */
        public class UnknownWorkplace : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownWorkplace

            override fun hashCode(): Int = UnknownWorkplace::class.hashCode()

            override fun toString(): String = "Failed.UnknownWorkplace"
        }
    }
}
