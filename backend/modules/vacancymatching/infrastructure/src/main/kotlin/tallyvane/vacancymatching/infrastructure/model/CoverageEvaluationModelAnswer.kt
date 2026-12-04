package tallyvane.vacancymatching.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * The JSON the spec `evaluate_requirement_coverage@1` answers with: one coverage for each requirement the model judged.
 */
@Serializable
internal data class CoverageEvaluationModelAnswer(val coverages: List<RequirementCoverageModelAnswer>) {
    override fun toString(): String = "CoverageEvaluationModelAnswer(${coverages.size})"
}
