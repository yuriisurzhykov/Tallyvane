package tallyvane.vacancymatching.application.port.evaluation

import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationRequest

/**
 * A [RequirementCoverageEvaluator] that answers with a fixed [outcome] and keeps every request it was asked.
 */
class RequirementCoverageEvaluatorFake(private val outcome: CoverageEvaluationOutcome) : RequirementCoverageEvaluator {
    private val asked = mutableListOf<CoverageEvaluationRequest>()

    /**
     * The requests the fake was asked, in order.
     */
    val requests: List<CoverageEvaluationRequest> get() = asked.toList()

    override suspend fun evaluate(request: CoverageEvaluationRequest): CoverageEvaluationOutcome {
        asked += request
        return outcome
    }

    override fun toString(): String = "RequirementCoverageEvaluatorFake(${asked.size})"
}
