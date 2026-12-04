package tallyvane.vacancymatching.infrastructure.model

import tallyvane.vacancymatching.application.model.evaluation.EvidenceFactView
import tallyvane.vacancymatching.domain.coverage.ProposedRequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import tallyvane.vacancymatching.domain.coverage.RequirementToCover
import kotlin.uuid.Uuid

/**
 * Gives the requirements and facts of one request short ids the model can cite, such as "r1" and "f1", and maps the
 * model's citations back to the ids of the domain. A citation that names nothing of this request is dropped, and so is
 * a citation beyond the cap on facts per requirement.
 */
internal class CoverageShortIds(
    private val requirements: List<RequirementToCover>,
    private val facts: List<EvidenceFactView>,
) {
    private val requirementIdByShortId: Map<String, Uuid> =
        requirements.indices.associate { requirementShortId(it) to requirements[it].id }
    private val factIdByShortId: Map<String, Uuid> = facts.indices.associate { factShortId(it) to facts[it].id }

    /**
     * The requirements as the spec takes them, in the order of the request.
     */
    fun requirementInputs(): List<CoverageRequirementModelInput> = requirements.mapIndexed { index, requirement ->
        CoverageRequirementModelInput(
            requirementShortId(index),
            requirement.summary,
            priorityNameOf(requirement.priority),
            requirement.skills,
        )
    }

    /**
     * The facts as the spec takes them, in the order of the request.
     */
    fun factInputs(): List<CoverageFactModelInput> = facts.mapIndexed { index, fact ->
        CoverageFactModelInput(factShortId(index), fact.category, fact.text, fact.skills)
    }

    /**
     * The proposal the model made for one requirement with the [level] it named, or null when the requirement's
     * short id is unknown. Facts with unknown or repeated short ids are dropped.
     */
    fun proposalOf(
        coverage: RequirementCoverageModelAnswer,
        level: RequirementCoverageLevel,
    ): ProposedRequirementCoverage? {
        val requirementId = requirementIdByShortId[coverage.requirement] ?: return null
        val factIds = coverage.facts.take(MAX_FACTS_PER_REQUIREMENT).mapNotNull { factIdByShortId[it] }.distinct()
        return ProposedRequirementCoverage(requirementId, level, factIds, coverage.note)
    }

    private fun requirementShortId(index: Int): String = "r${index + 1}"

    private fun factShortId(index: Int): String = "f${index + 1}"

    private fun priorityNameOf(priority: RequirementCoveragePriority): String = when (priority) {
        RequirementCoveragePriority.Required -> "required"
        RequirementCoveragePriority.NiceToHave -> "nice_to_have"
    }

    override fun toString(): String = "CoverageShortIds(${requirements.size}, ${facts.size})"

    private companion object {
        const val MAX_FACTS_PER_REQUIREMENT = 10
    }
}
