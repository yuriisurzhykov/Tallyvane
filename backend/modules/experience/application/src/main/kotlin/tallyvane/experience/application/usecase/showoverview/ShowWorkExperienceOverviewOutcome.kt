package tallyvane.experience.application.usecase.showoverview

import tallyvane.experience.application.model.WorkExperienceOverviewView

/**
 * What asking for the experience of an account answers.
 */
public sealed interface ShowWorkExperienceOverviewOutcome {
    /**
     * Everything the account has told, empty where it told nothing.
     */
    public class Shown(public val overview: WorkExperienceOverviewView) : ShowWorkExperienceOverviewOutcome {
        override fun equals(other: Any?): Boolean = other is Shown && other.overview == overview

        override fun hashCode(): Int = overview.hashCode()

        override fun toString(): String = "Shown($overview)"
    }
}
