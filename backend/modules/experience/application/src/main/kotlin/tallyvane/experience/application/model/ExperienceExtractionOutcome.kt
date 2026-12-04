package tallyvane.experience.application.model

import tallyvane.experience.domain.fact.ProposedExperienceFact

/**
 * What the model answered about a person's words. Every way it can fail is a value, so the words can be kept all the
 * same.
 */
public sealed interface ExperienceExtractionOutcome {
    /**
     * The places the model heard, each with its facts, and the facts it heard no place for. Nothing here is checked
     * against the words yet.
     */
    public class Extracted(
        public val workplaces: List<HeardExperienceWorkplace>,
        public val factsWithoutWorkplace: List<ProposedExperienceFact>,
    ) : ExperienceExtractionOutcome {
        override fun equals(other: Any?): Boolean = other is Extracted &&
            other.workplaces == workplaces &&
            other.factsWithoutWorkplace == factsWithoutWorkplace

        override fun hashCode(): Int = listOf(workplaces, factsWithoutWorkplace).hashCode()

        override fun toString(): String = "ExperienceExtractionOutcome.Extracted(workplaces=${workplaces.size})"
    }

    /**
     * The model could not be asked or did not answer in the form the spec asks for.
     */
    public class Unavailable : ExperienceExtractionOutcome {
        override fun equals(other: Any?): Boolean = other is Unavailable

        override fun hashCode(): Int = Unavailable::class.hashCode()

        override fun toString(): String = "ExperienceExtractionOutcome.Unavailable"
    }

    /**
     * The account has spent what a day allows, and the model was not asked.
     */
    public class OverBudget : ExperienceExtractionOutcome {
        override fun equals(other: Any?): Boolean = other is OverBudget

        override fun hashCode(): Int = OverBudget::class.hashCode()

        override fun toString(): String = "ExperienceExtractionOutcome.OverBudget"
    }
}
