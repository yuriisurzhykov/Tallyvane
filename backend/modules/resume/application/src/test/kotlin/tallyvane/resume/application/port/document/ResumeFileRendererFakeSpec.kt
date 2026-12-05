package tallyvane.resume.application.port.document

import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import tallyvane.resume.application.model.file.ResumeFileFormat
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome
import tallyvane.resume.domain.resume.ResumeTemplate
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts

private val PDF_BYTES = byteArrayOf(0x25, 0x50, 0x44, 0x46)

class ResumeFileRendererFakeSpec : ResumeFileRendererConformance() {
    override suspend fun fresh(): ResumeFileRenderer =
        ResumeFileRendererFake(ResumeFileFormat.Pdf, ResumeFileRenderingOutcome.Failed("typst unavailable"))

    init {
        "gives back the configured outcome and keeps every document it was asked to render" {
            val rendered = ResumeFileRenderingOutcome.Rendered(PDF_BYTES, 1)
            val renderer = ResumeFileRendererFake(ResumeFileFormat.Pdf, rendered)
            val document = ResumeDocument(
                ResumeHeaderContacts(null, null, null, null, null, null, null),
                "",
                emptyList(),
                emptyList(),
                ResumeTemplate.Plain,
            )

            renderer.render(document) shouldBe rendered
            renderer.documents shouldHaveSize 1
        }
    }
}
