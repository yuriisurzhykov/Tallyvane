package tallyvane.vacancymatching.application.port.evaluation

import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationRequest

/**
 * Asks the language model how the facts of a person cover the requirements of a vacancy.
 *
 * Never called inside a transaction, because a model call takes seconds. Its answer is untrusted: it becomes coverages
 * only through the assessment flow.
 */
public interface RequirementCoverageEvaluator {
    /**
     * Evaluates the requirements of [request] against its facts and says how the model answered.
     */
    public suspend fun evaluate(request: CoverageEvaluationRequest): CoverageEvaluationOutcome
}
