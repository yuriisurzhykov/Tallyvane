package tallyvane.resume.application.port.document

import tallyvane.resume.application.model.file.ResumeFileReadabilityOutcome

/**
 * A [ResumeFileReadabilityVerifier] that answers every check with a fixed [outcome] and keeps the expected lines of
 * every check it was asked.
 */
class ResumeFileReadabilityVerifierFake(private val outcome: ResumeFileReadabilityOutcome) :
    ResumeFileReadabilityVerifier {
    private val asked = mutableListOf<List<String>>()

    /**
     * The expected lines of each check the fake was asked, in order.
     */
    val checkedLines: List<List<String>> get() = asked.toList()

    override fun verify(file: ByteArray, expectedLines: List<String>): ResumeFileReadabilityOutcome {
        asked += expectedLines
        return outcome
    }

    override fun toString(): String = "ResumeFileReadabilityVerifierFake(${asked.size})"
}
