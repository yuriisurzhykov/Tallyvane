package tallyvane.vacancies.infrastructure.model

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import tallyvane.platform.kernel.UntrustedText
import tallyvane.platform.llm.ModelCall
import tallyvane.platform.llm.ModelReply
import tallyvane.platform.llm.ModelTier
import tallyvane.platform.llm.core.Model
import tallyvane.vacancies.application.model.VacancyExtractionOutcome
import tallyvane.vacancies.application.port.model.VacancyRequirementExtractor
import tallyvane.vacancies.domain.vacancy.VacancyEmployer
import kotlin.uuid.Uuid

/**
 * [VacancyRequirementExtractor] over the language model, by the spec `extract_vacancy_requirements@1`. An answer
 * that is not the JSON the spec asks for is unavailable, not a reason to guess what the text meant.
 */
internal class LanguageModelVacancyRequirementExtractor(private val model: Model, private val skills: List<String>) :
    VacancyRequirementExtractor {
    private val json = Json { ignoreUnknownKeys = true }
    private val instructions = prompt()

    override suspend fun extract(text: UntrustedText, account: Uuid): VacancyExtractionOutcome {
        val input = json.encodeToString(VacancyExtractionModelInput(text.cleaned(), skills))
        return when (val reply = model.ask(ModelCall(SPEC, ModelTier.Fast, instructions, input, account))) {
            is ModelReply.Answered -> readAnswer(reply.text)
            is ModelReply.Unavailable -> VacancyExtractionOutcome.Unavailable()
            is ModelReply.OverBudget -> VacancyExtractionOutcome.OverBudget()
        }
    }

    private fun readAnswer(text: String): VacancyExtractionOutcome = try {
        val answer = json.decodeFromString<VacancyExtractionModelAnswer>(
            text.substringAfter("```json").substringBeforeLast("```").trim(),
        )
        val proposed = answer.requirements.map { it.proposed() }
        if (proposed.contains(null)) {
            VacancyExtractionOutcome.Unavailable()
        } else {
            VacancyExtractionOutcome.Extracted(
                VacancyEmployer(answer.company, answer.position),
                proposed.filterNotNull(),
            )
        }
        // An unparseable model reply is expected; its exception may quote the person, so it is not stored or logged.
    } catch (@Suppress("SwallowedException") unreadable: SerializationException) {
        VacancyExtractionOutcome.Unavailable()
    }

    private fun prompt(): String =
        checkNotNull(LanguageModelVacancyRequirementExtractor::class.java.getResource("/prompts/$PROMPT.txt")) {
            "prompt $PROMPT is missing"
        }.readText()

    override fun toString(): String = "LanguageModelVacancyRequirementExtractor($model)"

    private companion object {
        const val SPEC = "extract_vacancy_requirements@1"
        const val PROMPT = "extract_vacancy_requirements"
    }
}
