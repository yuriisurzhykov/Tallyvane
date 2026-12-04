package tallyvane.resume.infrastructure.model

import tallyvane.resume.application.model.writing.WrittenResumeLineView

/**
 * Turns the lines of a model answer into the lines the flows check: the text is cleaned, a blank or over-long line is
 * dropped, and so is a line that cites no fact of the request, because a resume line always rests on a fact. At most
 * [MAX_LINES] lines are read.
 */
internal class ModelLineAnswerReader(private val cleaner: ModelTextCleaner) {
    /**
     * The lines of [answers] that are kept, in their order.
     */
    fun linesOf(answers: List<ResumeLineModelAnswer>, ids: ResumeFactShortIds): List<WrittenResumeLineView> =
        answers.take(MAX_LINES).mapNotNull { answer -> lineOf(answer, ids) }

    private fun lineOf(answer: ResumeLineModelAnswer, ids: ResumeFactShortIds): WrittenResumeLineView? {
        val text = cleaner.clean(answer.text).trim()
        val factIds = ids.idsOf(answer.facts)
        return if (text.isEmpty() || text.length > MAX_LINE_LENGTH || factIds.isEmpty()) {
            null
        } else {
            WrittenResumeLineView(factIds, text)
        }
    }

    override fun toString(): String = "ModelLineAnswerReader"

    private companion object {
        /**
         * The same limit the resume line policy puts on a kept line.
         */
        const val MAX_LINE_LENGTH = 250
        const val MAX_LINES = 50
    }
}
