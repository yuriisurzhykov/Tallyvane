package tallyvane.vacancymatching.application.model.evaluation

import tallyvane.vacancymatching.domain.coverage.ProposedRequirementCoverage

/**
 * How the model answered an evaluation: with the coverages it proposed, with no answer, or not at all because today's
 * budget is spent.
 */
public sealed interface CoverageEvaluationOutcome {
    /**
     * The model answered with [proposed] coverages. They are untrusted until the assessment flow accepts them.
     */
    public class Evaluated(public val proposed: List<ProposedRequirementCoverage>) : CoverageEvaluationOutcome {
        override fun equals(other: Any?): Boolean = other is Evaluated && other.proposed == proposed

        override fun hashCode(): Int = proposed.hashCode()

        override fun toString(): String = "Evaluated(${proposed.size})"
    }

    /**
     * The model gave no usable answer.
     */
    public class Unavailable : CoverageEvaluationOutcome {
        override fun equals(other: Any?): Boolean = other is Unavailable

        override fun hashCode(): Int = Unavailable::class.hashCode()

        override fun toString(): String = "Unavailable"
    }

    /**
     * The daily budget for model calls is spent.
     */
    public class OverBudget : CoverageEvaluationOutcome {
        override fun equals(other: Any?): Boolean = other is OverBudget

        override fun hashCode(): Int = OverBudget::class.hashCode()

        override fun toString(): String = "OverBudget"
    }
}
