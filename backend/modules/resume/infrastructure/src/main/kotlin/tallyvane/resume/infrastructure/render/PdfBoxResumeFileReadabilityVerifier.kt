package tallyvane.resume.infrastructure.render

import org.apache.pdfbox.Loader
import org.apache.pdfbox.text.PDFTextStripper
import tallyvane.resume.application.model.file.ResumeFileReadabilityOutcome
import tallyvane.resume.application.port.document.ResumeFileReadabilityVerifier
import java.io.IOException
import java.text.Normalizer

/**
 * Reads a rendered PDF with PDFBox and checks that each expected line is in it, in the same order.
 *
 * Both sides are compared without spaces and in Unicode NFKC form, so a line that the PDF wraps over two lines, or that
 * has different spacing, still counts as found. The file is read from memory and never written to disk.
 */
internal class PdfBoxResumeFileReadabilityVerifier : ResumeFileReadabilityVerifier {
    override fun verify(file: ByteArray, expectedLines: List<String>): ResumeFileReadabilityOutcome {
        val text = extractText(file) ?: return ResumeFileReadabilityOutcome.Unreadable(expectedLines)
        val missing = missingInOrder(compact(text), expectedLines)
        return if (missing.isEmpty()) {
            ResumeFileReadabilityOutcome.Readable()
        } else {
            ResumeFileReadabilityOutcome.Unreadable(missing)
        }
    }

    private fun extractText(file: ByteArray): String? = try {
        Loader.loadPDF(file).use { document -> PDFTextStripper().getText(document) }
    } catch (expected: IOException) {
        // A file PDFBox cannot read is the expected answer here: the verifier reports it as unreadable. The exception
        // message may quote the file, so it is neither kept nor logged.
        null
    }

    private fun missingInOrder(text: String, expectedLines: List<String>): List<String> {
        var cursor = 0
        val missing = mutableListOf<String>()
        for (line in expectedLines) {
            val wanted = compact(line)
            val position = text.indexOf(wanted, cursor)
            if (position < 0) {
                missing += line
            } else {
                cursor = position + wanted.length
            }
        }
        return missing
    }

    private fun compact(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFKC).filterNot { it.isWhitespace() }

    override fun toString(): String = "PdfBoxResumeFileReadabilityVerifier"
}
