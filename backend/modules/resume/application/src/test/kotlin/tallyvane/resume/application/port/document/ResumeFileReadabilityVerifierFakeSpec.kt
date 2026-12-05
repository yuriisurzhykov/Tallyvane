package tallyvane.resume.application.port.document

import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import tallyvane.resume.application.model.file.ResumeFileReadabilityOutcome

class ResumeFileReadabilityVerifierFakeSpec : ResumeFileReadabilityVerifierConformance() {
    override fun fresh(): ResumeFileReadabilityVerifier =
        ResumeFileReadabilityVerifierFake(ResumeFileReadabilityOutcome.Readable())

    init {
        "gives back the configured outcome and keeps the lines of every check it was asked" {
            val missing = ResumeFileReadabilityOutcome.Unreadable(listOf("line"))
            val verifier = ResumeFileReadabilityVerifierFake(missing)

            verifier.verify(ByteArray(0), listOf("line")) shouldBe missing
            verifier.checkedLines shouldHaveSize 1
        }
    }
}
