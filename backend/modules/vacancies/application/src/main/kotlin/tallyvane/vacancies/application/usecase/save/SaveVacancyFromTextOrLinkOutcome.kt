package tallyvane.vacancies.application.usecase.save

import tallyvane.platform.kernel.Failure
import kotlin.uuid.Uuid

/**
 * What saving a vacancy answers: the new vacancy, the vacancy this text was already saved as, or the refusal.
 */
public sealed interface SaveVacancyFromTextOrLinkOutcome {
    /**
     * The vacancy was kept as a new one.
     */
    public class Saved(public val vacancyId: Uuid) : SaveVacancyFromTextOrLinkOutcome {
        override fun equals(other: Any?): Boolean = other is Saved && other.vacancyId == vacancyId

        override fun hashCode(): Int = vacancyId.hashCode()

        override fun toString(): String = "Saved($vacancyId)"
    }

    /**
     * The same text was already kept for this account, so nothing was written.
     */
    public class AlreadySaved(public val vacancyId: Uuid) : SaveVacancyFromTextOrLinkOutcome {
        override fun equals(other: Any?): Boolean = other is AlreadySaved && other.vacancyId == vacancyId

        override fun hashCode(): Int = vacancyId.hashCode()

        override fun toString(): String = "AlreadySaved($vacancyId)"
    }

    /**
     * The vacancy was refused, and nothing was written.
     */
    public sealed interface Failed :
        SaveVacancyFromTextOrLinkOutcome,
        Failure {
        /**
         * Nothing was given, or only blanks.
         */
        public class Empty : Failed {
            override fun equals(other: Any?): Boolean = other is Empty

            override fun hashCode(): Int = Empty::class.hashCode()

            override fun toString(): String = "Failed.Empty"
        }

        /**
         * The text is longer than the backend keeps.
         */
        public class TooLong : Failed {
            override fun equals(other: Any?): Boolean = other is TooLong

            override fun hashCode(): Int = TooLong::class.hashCode()

            override fun toString(): String = "Failed.TooLong"
        }

        /**
         * The link was given, but its page cannot be read.
         */
        public class PageUnreadable : Failed {
            override fun equals(other: Any?): Boolean = other is PageUnreadable

            override fun hashCode(): Int = PageUnreadable::class.hashCode()

            override fun toString(): String = "Failed.PageUnreadable"
        }
    }
}
