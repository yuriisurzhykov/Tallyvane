package tallyvane.resume.infrastructure.model

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import tallyvane.platform.llm.ModelCall
import tallyvane.platform.llm.ModelReply
import tallyvane.platform.llm.ModelTier
import tallyvane.platform.llm.core.Model
import tallyvane.resume.application.model.writing.ResumeRewritingRequest
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.application.model.writing.ResumeWritingRequest
import tallyvane.resume.application.port.model.ResumeLineWriter

/**
 * [ResumeLineWriter] over the language model, by the specs `write_resume_lines@1` and `rewrite_resume_line@1`. The
 * model sees short fact ids only, and the ids it cites are mapped back here. An answer that is not the JSON the spec
 * asks for is unavailable, never a guess at what the model meant. The text it gives is cleaned and bounded by
 * [ModelLineAnswerReader] before any flow sees it.
 */
internal class LanguageModelResumeLineWriter(private val model: Model) : ResumeLineWriter {
    private val json = Json
    private val reader = ModelLineAnswerReader(ModelTextCleaner())
    private val writingInstructions = prompt(WRITING_PROMPT)
    private val rewritingInstructions = prompt(REWRITING_PROMPT)

    override suspend fun writeLines(request: ResumeWritingRequest): ResumeWritingOutcome {
        if (request.facts.isEmpty()) return ResumeWritingOutcome.Written(emptyList())
        val ids = ResumeFactShortIds(request.facts)
        val input = ResumeWritingModelInput(ids.factInputs())
        val call = ModelCall(
            WRITING_SPEC,
            ModelTier.Careful,
            writingInstructions,
            json.encodeToString(input),
            request.account,
        )
        return outcomeOf(model.ask(call)) { text -> readWriting(text, ids) }
    }

    override suspend fun rewriteLine(request: ResumeRewritingRequest): ResumeWritingOutcome {
        val ids = ResumeFactShortIds(request.facts)
        val input = ResumeRewritingModelInput(request.lineText, request.instruction, ids.factInputs())
        val call = ModelCall(
            REWRITING_SPEC,
            ModelTier.Careful,
            rewritingInstructions,
            json.encodeToString(input),
            request.account,
        )
        return outcomeOf(model.ask(call)) { text -> readRewriting(text, ids) }
    }

    private fun outcomeOf(reply: ModelReply, readText: (String) -> ResumeWritingOutcome): ResumeWritingOutcome =
        when (reply) {
            is ModelReply.Answered -> readText(reply.text)
            is ModelReply.Unavailable -> ResumeWritingOutcome.Unavailable()
            is ModelReply.OverBudget -> ResumeWritingOutcome.OverBudget()
        }

    private fun readWriting(text: String, ids: ResumeFactShortIds): ResumeWritingOutcome {
        val answer = decodedOrNull<ResumeWritingModelAnswer>(text) ?: return ResumeWritingOutcome.Unavailable()
        return ResumeWritingOutcome.Written(reader.linesOf(answer.lines, ids))
    }

    private fun readRewriting(text: String, ids: ResumeFactShortIds): ResumeWritingOutcome {
        val answer = decodedOrNull<ResumeLineModelAnswer>(text) ?: return ResumeWritingOutcome.Unavailable()
        val lines = reader.linesOf(listOf(answer), ids)
        return if (lines.isEmpty()) ResumeWritingOutcome.Unavailable() else ResumeWritingOutcome.Written(lines)
    }

    private inline fun <reified T> decodedOrNull(text: String): T? = try {
        json.decodeFromString<T>(text.substringAfter("```json").substringBeforeLast("```").trim())
        // An unparseable model reply is expected; its exception may quote the person, so it is not stored or logged.
    } catch (@Suppress("SwallowedException") unreadable: SerializationException) {
        null
    }

    private fun prompt(name: String): String =
        checkNotNull(LanguageModelResumeLineWriter::class.java.getResource("/prompts/$name.txt")) {
            "prompt $name is missing"
        }.readText()

    override fun toString(): String = "LanguageModelResumeLineWriter($model)"

    private companion object {
        const val WRITING_SPEC = "write_resume_lines@1"
        const val REWRITING_SPEC = "rewrite_resume_line@1"
        const val WRITING_PROMPT = "write_resume_lines"
        const val REWRITING_PROMPT = "rewrite_resume_line"
    }
}
