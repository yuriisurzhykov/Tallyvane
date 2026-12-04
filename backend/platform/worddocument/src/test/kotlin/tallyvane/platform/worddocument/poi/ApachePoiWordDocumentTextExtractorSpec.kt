package tallyvane.platform.worddocument.poi

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.apache.poi.xwpf.usermodel.XWPFDocument
import tallyvane.platform.worddocument.WordDocumentExtractionOutcome
import tallyvane.platform.worddocument.WordDocumentParagraph
import tallyvane.platform.worddocument.WordParagraphStyle
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.io.path.createTempFile
import kotlin.io.path.deleteIfExists
import kotlin.io.path.writeText
import kotlin.random.Random

private const val DOCUMENT_PART = "word/document.xml"
private const val MEGABYTE = 1024 * 1024
private const val SECRET_TEXT = "local secret"

class ApachePoiWordDocumentTextExtractorSpec : StringSpec() {
    private val extractor = ApachePoiWordDocumentTextExtractor()
    private val writer = ApachePoiWordDocumentWriter()

    init {
        "reads the paragraphs of a table in document order" {
            val outcome = extractor.extract(tableDocument())

            outcome.shouldBeInstanceOf<WordDocumentExtractionOutcome.Extracted>().paragraphs shouldBe listOf(
                WordDocumentParagraph("Before the table", WordParagraphStyle.Body),
                WordDocumentParagraph("First cell", WordParagraphStyle.Body),
                WordDocumentParagraph("Second cell", WordParagraphStyle.Body),
                WordDocumentParagraph("After the table", WordParagraphStyle.Body),
            )
        }

        "refuses bytes that are not a zip archive" {
            extractor.extract("plain text".toByteArray()) shouldBe WordDocumentExtractionOutcome.NotAWordDocument()
        }

        "refuses a zip archive without the main document part" {
            val bytes = zipOf(mapOf("word/other.xml" to "<x/>".toByteArray()))

            extractor.extract(bytes) shouldBe WordDocumentExtractionOutcome.NotAWordDocument()
        }

        "refuses a document part that is not valid XML" {
            val bytes = replacePart(writer.write(emptyList()), DOCUMENT_PART, "<w:document".toByteArray())

            extractor.extract(bytes) shouldBe WordDocumentExtractionOutcome.NotAWordDocument()
        }

        "refuses input over ten megabytes" {
            extractor.extract(ByteArray(10 * MEGABYTE + 1)) shouldBe WordDocumentExtractionOutcome.TooLarge()
        }

        "refuses an archive whose unpacked content passes fifty megabytes" {
            val random = Random(seed = 7)
            val content = ByteArray(52 * MEGABYTE) {
                if (random.nextBoolean()) 'a'.code.toByte() else 'b'.code.toByte()
            }

            extractor.extract(zipOf(mapOf(DOCUMENT_PART to content))) shouldBe WordDocumentExtractionOutcome.TooLarge()
        }

        "refuses a small archive that inflates far beyond its compressed size" {
            val bomb = zipOf(mapOf(DOCUMENT_PART to ByteArray(20 * MEGABYTE)))

            extractor.extract(bomb) shouldBe WordDocumentExtractionOutcome.TooLarge()
        }

        "does not read a local file named by an external entity" {
            val secret = createTempFile(suffix = ".txt")
            try {
                secret.writeText(SECRET_TEXT)
                val xml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<!DOCTYPE w:document [<!ENTITY leak SYSTEM "${secret.toUri()}">]>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body><w:p><w:r><w:t>&leak;</w:t></w:r></w:p></w:body></w:document>"""
                val bytes = replacePart(writer.write(emptyList()), DOCUMENT_PART, xml.toByteArray())

                val outcome = extractor.extract(bytes)

                val readText = (outcome as? WordDocumentExtractionOutcome.Extracted)
                    ?.paragraphs
                    ?.joinToString { it.text }
                    .orEmpty()
                readText.contains(SECRET_TEXT) shouldBe false
            } finally {
                secret.deleteIfExists()
            }
        }
    }

    private fun tableDocument(): ByteArray {
        val document = XWPFDocument()
        document.createParagraph().createRun().setText("Before the table")
        val table = document.createTable(1, 2)
        table.getRow(0).getCell(0).text = "First cell"
        table.getRow(0).getCell(1).text = "Second cell"
        document.createParagraph().createRun().setText("After the table")
        return ByteArrayOutputStream().use { out ->
            document.write(out)
            out.toByteArray()
        }
    }

    private fun zipOf(parts: Map<String, ByteArray>): ByteArray = ByteArrayOutputStream().use { bytes ->
        ZipOutputStream(bytes).use { zip ->
            parts.forEach { (name, content) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(content)
                zip.closeEntry()
            }
        }
        bytes.toByteArray()
    }

    private fun replacePart(docx: ByteArray, name: String, content: ByteArray): ByteArray {
        val parts = LinkedHashMap<String, ByteArray>()
        ZipInputStream(docx.inputStream()).use { zip ->
            generateSequence { zip.nextEntry }.forEach { entry ->
                parts[entry.name] = zip.readBytes()
            }
        }
        parts[name] = content
        return zipOf(parts)
    }
}
