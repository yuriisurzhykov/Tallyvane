package tallyvane.resume.web

import tallyvane.resume.application.model.file.ResumeFileReadabilityOutcome
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome

/**
 * What the file renderers and the readability check of a test of the downloads answer. The defaults are the answers of
 * a healthy system: a PDF that reads back and a Word file.
 */
class ResumeFileOutcomes(
    val pdf: ResumeFileRenderingOutcome = ResumeFileRenderingOutcome.Rendered(PDF_BYTES, 1),
    val word: ResumeFileRenderingOutcome = ResumeFileRenderingOutcome.Rendered(WORD_BYTES, null),
    val readable: ResumeFileReadabilityOutcome = ResumeFileReadabilityOutcome.Readable(),
) {
    override fun toString(): String = "ResumeFileOutcomes"

    companion object {
        val PDF_BYTES: ByteArray = byteArrayOf(37, 80, 68, 70, 1, 2, 3)
        val WORD_BYTES: ByteArray = byteArrayOf(80, 75, 3, 4, 9, 8, 7)
    }
}
