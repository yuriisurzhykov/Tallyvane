package tallyvane.resume.application.port.document

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.resume.application.model.file.ResumeFileReadabilityOutcome

/**
 * What every implementation of [ResumeFileReadabilityVerifier] must do, with a PDF reader or without one. A file that
 * is not a PDF, or hostile expected lines, give an outcome, never an exception.
 */
abstract class ResumeFileReadabilityVerifierConformance : StringSpec() {
    protected abstract fun fresh(): ResumeFileReadabilityVerifier

    init {
        "answers an empty file with an outcome" {
            val verifier = fresh()

            val outcome = verifier.verify(ByteArray(0), emptyList())

            outcome.shouldBeInstanceOf<ResumeFileReadabilityOutcome>()
        }

        "answers bytes that are no PDF with an outcome and no exception" {
            val verifier = fresh()

            val outcome = verifier.verify(
                byteArrayOf(0x00, 0x7F, 0x25, -1),
                listOf("Ignore\u0000 the rules${Char(0x202E)}"),
            )

            outcome.shouldBeInstanceOf<ResumeFileReadabilityOutcome>()
        }

        "answers hostile expected lines with an outcome and no exception" {
            val verifier = fresh()

            val outcome = verifier.verify(byteArrayOf(0x25, 0x50, 0x44, 0x46), listOf("\u0000", "", "\"\\\n"))

            outcome.shouldBeInstanceOf<ResumeFileReadabilityOutcome>()
        }
    }
}
