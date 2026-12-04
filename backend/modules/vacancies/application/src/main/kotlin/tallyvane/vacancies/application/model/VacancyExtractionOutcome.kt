package tallyvane.vacancies.application.model

import tallyvane.vacancies.domain.requirement.ProposedVacancyRequirement
import tallyvane.vacancies.domain.vacancy.VacancyEmployer

/**
 * What the model answered about a vacancy text. Every way it can fail is a value, so the caller decides what to show.
 */
public sealed interface VacancyExtractionOutcome {
    /**
     * The model read the employer and proposed these requirements. They are not yet checked against the text.
     */
    public class Extracted(
        public val employer: VacancyEmployer,
        public val requirements: List<ProposedVacancyRequirement>,
    ) : VacancyExtractionOutcome {
        override fun equals(other: Any?): Boolean =
            other is Extracted && other.employer == employer && other.requirements == requirements

        override fun hashCode(): Int = listOf(employer, requirements).hashCode()

        override fun toString(): String = "VacancyExtractionOutcome.Extracted(${requirements.size})"
    }

    /**
     * The model could not be asked or did not answer in the form the spec asks for.
     */
    public class Unavailable : VacancyExtractionOutcome {
        override fun equals(other: Any?): Boolean = other is Unavailable

        override fun hashCode(): Int = Unavailable::class.hashCode()

        override fun toString(): String = "VacancyExtractionOutcome.Unavailable"
    }

    /**
     * The account has spent what a day allows, and the model was not asked.
     */
    public class OverBudget : VacancyExtractionOutcome {
        override fun equals(other: Any?): Boolean = other is OverBudget

        override fun hashCode(): Int = OverBudget::class.hashCode()

        override fun toString(): String = "VacancyExtractionOutcome.OverBudget"
    }
}
