package tallyvane.vacancymatching.application.model.evaluation

import tallyvane.vacancymatching.domain.coverage.RequirementToCover
import kotlin.uuid.Uuid

/**
 * What the model is asked to evaluate: the account, the requirements to judge, the facts it may cite, and the topics
 * the person said they have no experience of.
 */
public class CoverageEvaluationRequest(
    public val account: Uuid,
    public val requirements: List<RequirementToCover>,
    public val facts: List<EvidenceFactView>,
    public val missingTopics: List<String>,
) {
    override fun equals(other: Any?): Boolean = other is CoverageEvaluationRequest &&
        other.account == account &&
        other.requirements == requirements &&
        other.facts == facts &&
        other.missingTopics == missingTopics

    override fun hashCode(): Int = listOf(account, requirements, facts, missingTopics).hashCode()

    override fun toString(): String =
        "CoverageEvaluationRequest($account, requirements=${requirements.size}, facts=${facts.size})"
}
