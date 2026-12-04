package tallyvane.experience.infrastructure.model

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import tallyvane.experience.application.model.FollowUpQuestionOutcome
import tallyvane.experience.application.model.FollowUpQuestionRequest
import tallyvane.experience.application.port.model.FollowUpQuestionWriter
import tallyvane.experience.domain.followup.MissingExperienceDetailKind
import tallyvane.platform.llm.ModelCall
import tallyvane.platform.llm.ModelReply
import tallyvane.platform.llm.ModelTier
import tallyvane.platform.llm.core.Model

/**
 * [FollowUpQuestionWriter] over the language model, by the spec `write_follow_up_question@1`. Whatever is not a usable
 * answer, a failed call included, is undecided: the prepared question serves then.
 */
internal class LanguageModelFollowUpQuestionWriter(private val model: Model) : FollowUpQuestionWriter {
    private val json = Json { ignoreUnknownKeys = true }
    private val instructions = prompt()

    override suspend fun write(request: FollowUpQuestionRequest): FollowUpQuestionOutcome {
        val input = json.encodeToString(FollowUpQuestionModelInput(request.words.cleaned(), key(request.missing)))
        val call = ModelCall(SPEC, ModelTier.Fast, instructions, input, request.account)
        return when (val reply = model.ask(call)) {
            is ModelReply.Answered -> readAnswer(reply.text)
            is ModelReply.Unavailable, is ModelReply.OverBudget -> FollowUpQuestionOutcome.Undecided()
        }
    }

    private fun readAnswer(text: String): FollowUpQuestionOutcome = try {
        val answer = json.decodeFromString<FollowUpQuestionModelAnswer>(
            text.substringAfter("```json").substringBeforeLast("```").trim(),
        )
        val question = answer.question?.trim().orEmpty()
        when {
            answer.status == "nothing_to_ask" -> FollowUpQuestionOutcome.NothingToAsk()
            answer.status == "question" && question.length in 1..LONGEST_QUESTION ->
                FollowUpQuestionOutcome.Question(question)

            else -> FollowUpQuestionOutcome.Undecided()
        }
        // An unparseable model reply is expected; its exception may quote the person, so it is not stored or logged.
    } catch (@Suppress("SwallowedException") unreadable: SerializationException) {
        FollowUpQuestionOutcome.Undecided()
    }

    private fun key(missing: MissingExperienceDetailKind): String = when (missing) {
        MissingExperienceDetailKind.Company -> "company"
        MissingExperienceDetailKind.Period -> "period"
        MissingExperienceDetailKind.PersonalContribution -> "personal_contribution"
        MissingExperienceDetailKind.MeasurableOutcome -> "measurable_outcome"
    }

    private fun prompt(): String =
        checkNotNull(LanguageModelFollowUpQuestionWriter::class.java.getResource("/prompts/$PROMPT.txt")) {
            "prompt $PROMPT is missing"
        }.readText()

    override fun toString(): String = "LanguageModelFollowUpQuestionWriter($model)"

    private companion object {
        const val SPEC = "write_follow_up_question@1"
        const val PROMPT = "write_follow_up_question"
        const val LONGEST_QUESTION = 200
    }
}
