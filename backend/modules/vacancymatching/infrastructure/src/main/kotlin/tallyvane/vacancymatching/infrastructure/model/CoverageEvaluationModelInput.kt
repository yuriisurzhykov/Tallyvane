package tallyvane.vacancymatching.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * The JSON the spec `evaluate_requirement_coverage@1` takes: the requirements to judge and the facts that may prove
 * them. Both lists name their items by short ids such as "r1" and "f1", never by the ids the database keeps.
 */
@Serializable
internal data class CoverageEvaluationModelInput(
    val requirements: List<CoverageRequirementModelInput>,
    val facts: List<CoverageFactModelInput>,
) {
    override fun toString(): String = "CoverageEvaluationModelInput(${requirements.size}, ${facts.size})"
}
