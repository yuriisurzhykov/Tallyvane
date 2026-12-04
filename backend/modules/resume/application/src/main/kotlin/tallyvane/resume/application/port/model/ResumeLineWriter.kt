package tallyvane.resume.application.port.model

import tallyvane.resume.application.model.writing.ResumeRewritingRequest
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.application.model.writing.ResumeWritingRequest

/**
 * Asks the language model to write the lines of a resume from the facts of a person, or to rewrite one line by the
 * person's instruction.
 *
 * Never called inside a transaction, because a model call takes seconds. Its answer is untrusted: the lines it gives
 * become resume lines only after the flows check them against their facts.
 */
public interface ResumeLineWriter {
    /**
     * Writes lines from the facts of [request] and says how the model answered.
     */
    public suspend fun writeLines(request: ResumeWritingRequest): ResumeWritingOutcome

    /**
     * Rewrites one line of [request] by its instruction and says how the model answered.
     */
    public suspend fun rewriteLine(request: ResumeRewritingRequest): ResumeWritingOutcome
}
