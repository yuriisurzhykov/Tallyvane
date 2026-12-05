package tallyvane.resume.infrastructure.render

import io.kotest.matchers.shouldBe
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.apache.pdfbox.pdmodel.font.Standard14Fonts
import tallyvane.resume.application.model.file.ResumeFileReadabilityOutcome
import tallyvane.resume.application.port.document.ResumeFileReadabilityVerifier
import tallyvane.resume.application.port.document.ResumeFileReadabilityVerifierConformance
import java.io.ByteArrayOutputStream

private const val FIRST_LINE_Y = 760f
private const val LINE_GAP = 16f

class PdfBoxResumeFileReadabilityVerifierSpec : ResumeFileReadabilityVerifierConformance() {
    override fun fresh(): ResumeFileReadabilityVerifier = PdfBoxResumeFileReadabilityVerifier()

    init {
        "finds the expected lines in the order they are written" {
            val pdf = pdfWith(listOf("Ada Lovelace", "Built the billing service", "Kotlin, SQL"))

            fresh().verify(pdf, listOf("Built the billing service", "Kotlin, SQL")) shouldBe
                ResumeFileReadabilityOutcome.Readable()
        }

        "refuses lines that are written in another order" {
            val pdf = pdfWith(listOf("first line", "second line"))

            fresh().verify(pdf, listOf("second line", "first line")) shouldBe
                ResumeFileReadabilityOutcome.Unreadable(listOf("first line"))
        }

        "names the expected line that is missing" {
            val pdf = pdfWith(listOf("Alpha line", "Gamma line"))

            fresh().verify(pdf, listOf("Alpha line", "Missing line", "Gamma line")) shouldBe
                ResumeFileReadabilityOutcome.Unreadable(listOf("Missing line"))
        }

        "finds a line that the PDF wraps over two lines" {
            val pdf = pdfWith(listOf("Built the tool for", "readers today"))

            fresh().verify(pdf, listOf("Built the tool for readers today")) shouldBe
                ResumeFileReadabilityOutcome.Readable()
        }

        "reports every expected line as missing for bytes that are no PDF" {
            fresh().verify(byteArrayOf(1, 2, 3), listOf("alpha")) shouldBe
                ResumeFileReadabilityOutcome.Unreadable(listOf("alpha"))
        }
    }

    private fun pdfWith(lines: List<String>): ByteArray = PDDocument().use { document ->
        document.addPage(PDPage())
        PDPageContentStream(document, document.getPage(0)).use { stream ->
            stream.setFont(PDType1Font(Standard14Fonts.FontName.HELVETICA), 12f)
            lines.forEachIndexed { index, line -> writeLine(stream, index, line) }
        }
        ByteArrayOutputStream().use { out ->
            document.save(out)
            out.toByteArray()
        }
    }

    private fun writeLine(stream: PDPageContentStream, index: Int, line: String) {
        stream.beginText()
        stream.newLineAtOffset(50f, FIRST_LINE_Y - index * LINE_GAP)
        stream.showText(line)
        stream.endText()
    }
}
