package tallyvane.experience.infrastructure.model

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import tallyvane.experience.application.model.ExperienceCorrectionRequest
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.ExperienceExtractionRequest
import tallyvane.experience.application.model.HeardExperienceWorkplace
import tallyvane.experience.application.port.model.ExperienceFactExtractor
import tallyvane.experience.domain.fact.ProposedExperienceFact
import tallyvane.experience.domain.workplace.WorkMonthText
import tallyvane.experience.domain.workplace.WorkPeriod
import tallyvane.platform.llm.ModelCall
import tallyvane.platform.llm.ModelReply
import tallyvane.platform.llm.ModelTier
import tallyvane.platform.llm.core.Model
import kotlin.uuid.Uuid

/**
 * [ExperienceFactExtractor] over the language model, by the specs `extract_experience_facts@2` and
 * `correct_experience_fact@2`. An answer that is not the JSON the spec asks for is unavailable, not a reason to guess
 * what the words meant.
 */
internal class LanguageModelExperienceFactExtractor(private val model: Model, private val skills: List<String>) :
    ExperienceFactExtractor {
    private val json = Json { ignoreUnknownKeys = true }
    private val months = WorkMonthText()
    private val extraction = prompt(EXTRACTION_PROMPT)
    private val correction = prompt(CORRECTION_PROMPT)

    override suspend fun extract(request: ExperienceExtractionRequest): ExperienceExtractionOutcome {
        val input = ExperienceExtractionModelInput(request.words.cleaned(), skills, topic = request.topic)
        return ask(call(EXTRACTION_SPEC, extraction, input, request.account))
    }

    override suspend fun extractCorrection(request: ExperienceCorrectionRequest): ExperienceExtractionOutcome {
        val input = ExperienceExtractionModelInput(
            request.words.cleaned(),
            skills,
            oldFact = request.oldText,
            oldQuote = request.oldQuote,
        )
        return ask(call(CORRECTION_SPEC, correction, input, request.account))
    }

    private fun call(
        spec: String,
        instructions: String,
        input: ExperienceExtractionModelInput,
        account: Uuid,
    ): ModelCall = ModelCall(spec, ModelTier.Fast, instructions, json.encodeToString(input), account)

    private suspend fun ask(call: ModelCall): ExperienceExtractionOutcome = when (val reply = model.ask(call)) {
        is ModelReply.Answered -> readAnswer(reply.text)
        is ModelReply.Unavailable -> ExperienceExtractionOutcome.Unavailable()
        is ModelReply.OverBudget -> ExperienceExtractionOutcome.OverBudget()
    }

    private fun readAnswer(text: String): ExperienceExtractionOutcome = try {
        heard(
            json.decodeFromString<ExperienceExtractionModelAnswer>(
                text.substringAfter("```json").substringBeforeLast("```").trim(),
            ),
        )
        // An unparseable model reply is expected; its exception may quote the person, so it is not stored or logged.
    } catch (@Suppress("SwallowedException") unreadable: SerializationException) {
        ExperienceExtractionOutcome.Unavailable()
    }

    private fun heard(answer: ExperienceExtractionModelAnswer): ExperienceExtractionOutcome {
        val proposed = answer.facts.mapNotNull { fact -> fact.proposed()?.let { fact.workplace to it } }
        val placed = proposed.all { (place, _) -> place == null || place in answer.workplaces.indices }
        return if (proposed.size == answer.facts.size && placed) {
            val facts = proposed.groupBy({ it.first }, { it.second })
            ExperienceExtractionOutcome.Extracted(
                answer.workplaces.mapIndexed { number, place -> workplace(place, facts[number].orEmpty()) },
                facts[null].orEmpty(),
            )
        } else {
            ExperienceExtractionOutcome.Unavailable()
        }
    }

    private fun workplace(
        place: ExtractedWorkplaceModelAnswer,
        facts: List<ProposedExperienceFact>,
    ): HeardExperienceWorkplace = HeardExperienceWorkplace(
        named(place.company),
        named(place.position),
        WorkPeriod(months.read(place.started), months.read(place.ended)),
        facts,
    )

    private fun named(name: String?): String? = name?.trim()?.takeIf { it.isNotEmpty() }

    private fun prompt(name: String): String =
        checkNotNull(LanguageModelExperienceFactExtractor::class.java.getResource("/prompts/$name.txt")) {
            "prompt $name is missing"
        }.readText()

    override fun toString(): String = "LanguageModelExperienceFactExtractor($model)"

    private companion object {
        const val EXTRACTION_SPEC = "extract_experience_facts@2"
        const val EXTRACTION_PROMPT = "extract_experience_facts"
        const val CORRECTION_SPEC = "correct_experience_fact@2"
        const val CORRECTION_PROMPT = "correct_experience_fact"
    }
}
