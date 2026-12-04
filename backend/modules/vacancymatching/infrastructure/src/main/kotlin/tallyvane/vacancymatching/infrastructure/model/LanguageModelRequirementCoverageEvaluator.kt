package tallyvane.vacancymatching.infrastructure.model

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import tallyvane.platform.llm.ModelCall
import tallyvane.platform.llm.ModelReply
import tallyvane.platform.llm.ModelTier
import tallyvane.platform.llm.core.Model
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationRequest
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluator
import tallyvane.vacancymatching.domain.coverage.ProposedRequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel

/**
 * [RequirementCoverageEvaluator] over the language model, by the spec `evaluate_requirement_coverage@1`. The model sees
 * short ids only, and the ids it cites are mapped back here. An answer that is not the JSON the spec asks for, or that
 * names a level the spec does not have, is unavailable, never a guess at what the model meant.
 */
internal class LanguageModelRequirementCoverageEvaluator(private val model: Model) : RequirementCoverageEvaluator {
    private val json = Json
    private val instructions = prompt()

    override suspend fun evaluate(request: CoverageEvaluationRequest): CoverageEvaluationOutcome {
        if (request.requirements.isEmpty()) return CoverageEvaluationOutcome.Evaluated(emptyList())
        val ids = CoverageShortIds(request.requirements, request.facts)
        val input = CoverageEvaluationModelInput(ids.requirementInputs(), ids.factInputs())
        val call = ModelCall(SPEC, ModelTier.Careful, instructions, json.encodeToString(input), request.account)
        return when (val reply = model.ask(call)) {
            is ModelReply.Answered -> readAnswer(reply.text, ids)
            is ModelReply.Unavailable -> CoverageEvaluationOutcome.Unavailable()
            is ModelReply.OverBudget -> CoverageEvaluationOutcome.OverBudget()
        }
    }

    private fun readAnswer(text: String, ids: CoverageShortIds): CoverageEvaluationOutcome = try {
        val answer = json.decodeFromString<CoverageEvaluationModelAnswer>(
            text.substringAfter("```json").substringBeforeLast("```").trim(),
        )
        proposedOf(answer, ids)
        // An unparseable model reply is expected; its exception may quote the person, so it is not stored or logged.
    } catch (@Suppress("SwallowedException") unreadable: SerializationException) {
        CoverageEvaluationOutcome.Unavailable()
    }

    private fun proposedOf(answer: CoverageEvaluationModelAnswer, ids: CoverageShortIds): CoverageEvaluationOutcome {
        val coverages = answer.coverages.take(MAX_COVERAGES)
        val levels = coverages.map { levelNamed(it.level) }
        if (levels.any { it == null }) return CoverageEvaluationOutcome.Unavailable()
        val proposed: List<ProposedRequirementCoverage> = coverages
            .zip(levels.filterNotNull()) { coverage, level -> ids.proposalOf(coverage, level) }
            .filterNotNull()
            .distinctBy { it.requirementId }
        return CoverageEvaluationOutcome.Evaluated(proposed)
    }

    private fun levelNamed(name: String): RequirementCoverageLevel? = when (name) {
        "present" -> RequirementCoverageLevel.Present
        "partial" -> RequirementCoverageLevel.Partial
        "missing" -> RequirementCoverageLevel.Missing
        else -> null
    }

    private fun prompt(): String =
        checkNotNull(LanguageModelRequirementCoverageEvaluator::class.java.getResource("/prompts/$PROMPT.txt")) {
            "prompt $PROMPT is missing"
        }.readText()

    override fun toString(): String = "LanguageModelRequirementCoverageEvaluator($model)"

    private companion object {
        const val SPEC = "evaluate_requirement_coverage@1"
        const val PROMPT = "evaluate_requirement_coverage"
        const val MAX_COVERAGES = 100
    }
}
