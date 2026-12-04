package tallyvane.nextstep.application.usecase.showhome

import tallyvane.nextstep.domain.step.HomeScreenNextStep

/**
 * What asking for the home screen answers: the one step it points at.
 */
public sealed interface ShowHomeScreenNextStepOutcome {
    /**
     * The step the home screen shows.
     */
    public class Shown(public val step: HomeScreenNextStep) : ShowHomeScreenNextStepOutcome {
        override fun equals(other: Any?): Boolean = other is Shown && other.step == step

        override fun hashCode(): Int = step.hashCode()

        override fun toString(): String = "Shown($step)"
    }
}
