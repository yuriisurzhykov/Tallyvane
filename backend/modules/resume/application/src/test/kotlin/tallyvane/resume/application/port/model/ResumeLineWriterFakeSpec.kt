package tallyvane.resume.application.port.model

import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.application.model.writing.ResumeWritingRequest
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")

class ResumeLineWriterFakeSpec : ResumeLineWriterConformance() {
    override suspend fun fresh(): ResumeLineWriter = ResumeLineWriterFake(ResumeWritingOutcome.Unavailable())

    init {
        "gives back the configured outcome and keeps every request it was asked" {
            val writer = ResumeLineWriterFake(ResumeWritingOutcome.OverBudget())
            val request = ResumeWritingRequest(ADA, emptyList())

            writer.writeLines(request) shouldBe ResumeWritingOutcome.OverBudget()
            writer.writingRequests shouldHaveSize 1
        }
    }
}
