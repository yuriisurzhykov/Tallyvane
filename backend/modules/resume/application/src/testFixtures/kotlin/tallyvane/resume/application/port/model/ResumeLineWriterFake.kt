package tallyvane.resume.application.port.model

import tallyvane.resume.application.model.writing.ResumeRewritingRequest
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.application.model.writing.ResumeWritingRequest

/**
 * A [ResumeLineWriter] that answers every request with a fixed [outcome] and keeps every request it was asked.
 */
class ResumeLineWriterFake(private val outcome: ResumeWritingOutcome) : ResumeLineWriter {
    private val writingAsked = mutableListOf<ResumeWritingRequest>()
    private val rewritingAsked = mutableListOf<ResumeRewritingRequest>()

    /**
     * The writing requests the fake was asked, in order.
     */
    val writingRequests: List<ResumeWritingRequest> get() = writingAsked.toList()

    /**
     * The rewriting requests the fake was asked, in order.
     */
    val rewritingRequests: List<ResumeRewritingRequest> get() = rewritingAsked.toList()

    override suspend fun writeLines(request: ResumeWritingRequest): ResumeWritingOutcome {
        writingAsked += request
        return outcome
    }

    override suspend fun rewriteLine(request: ResumeRewritingRequest): ResumeWritingOutcome {
        rewritingAsked += request
        return outcome
    }

    override fun toString(): String = "ResumeLineWriterFake(${writingAsked.size}, ${rewritingAsked.size})"
}
