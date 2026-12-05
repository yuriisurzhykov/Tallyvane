package tallyvane.resume.infrastructure.render

import tallyvane.platform.worddocument.WordDocumentWriter
import tallyvane.resume.application.model.file.ResumeFileFormat
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome
import tallyvane.resume.application.port.document.ResumeFileRenderer
import tallyvane.resume.domain.snapshot.ResumeDocument
import java.io.IOException

/**
 * Makes the Word file of a resume from its document. The file is plain: only paragraphs, with no template, because
 * programs that screen applications read it.
 *
 * A writer that fails answers a failed outcome, and the reason never holds the person's text.
 */
internal class WordResumeFileRenderer(private val writer: WordDocumentWriter) : ResumeFileRenderer {
    override val format: ResumeFileFormat = ResumeFileFormat.Word

    private val paragraphs = ResumeWordParagraphBuilder(XmlTextSanitizer())

    override suspend fun render(document: ResumeDocument): ResumeFileRenderingOutcome = try {
        ResumeFileRenderingOutcome.Rendered(writer.write(paragraphs.paragraphsOf(document)), null)
    } catch (failure: IOException) {
        ResumeFileRenderingOutcome.Failed("Word file could not be written: ${failure::class.simpleName}")
    }

    override fun toString(): String = "WordResumeFileRenderer"
}
