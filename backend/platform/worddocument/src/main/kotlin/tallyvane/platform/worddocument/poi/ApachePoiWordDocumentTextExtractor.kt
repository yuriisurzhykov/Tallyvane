package tallyvane.platform.worddocument.poi

import org.apache.poi.ooxml.POIXMLException
import org.apache.poi.openxml4j.util.ZipSecureFile
import org.apache.poi.xwpf.usermodel.IBodyElement
import org.apache.poi.xwpf.usermodel.XWPFDocument
import org.apache.poi.xwpf.usermodel.XWPFParagraph
import org.apache.poi.xwpf.usermodel.XWPFTable
import org.apache.poi.xwpf.usermodel.XWPFTableCell
import org.apache.poi.xwpf.usermodel.XWPFTableRow
import tallyvane.platform.worddocument.WordDocumentExtractionOutcome
import tallyvane.platform.worddocument.WordDocumentParagraph
import tallyvane.platform.worddocument.WordDocumentTextExtractor
import tallyvane.platform.worddocument.WordParagraphStyle
import java.io.ByteArrayInputStream
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

/**
 * Reads a DOCX file with Apache POI, refusing files that are too large or built to exhaust memory.
 *
 * The archive is walked once before POI opens it, and the walk stops as soon as the unpacked total passes the limit,
 * so a bomb is refused after little reading. The inflate-ratio rule is checked here as well as set on POI, so a
 * compression bomb is reported as too large and not as a broken file. Paragraphs are read in document order, table
 * cells included.
 */
internal class ApachePoiWordDocumentTextExtractor : WordDocumentTextExtractor {
    init {
        ZipSecureFile.setMinInflateRatio(MINIMUM_INFLATE_RATIO)
    }

    /**
     * The checks run cheapest first, so a bomb is not decompressed for the sake of a part name.
     */
    override fun extract(bytes: ByteArray): WordDocumentExtractionOutcome = when {
        bytes.size > MAXIMUM_INPUT_BYTES -> WordDocumentExtractionOutcome.TooLarge()
        else -> archiveRefusal(bytes) ?: if (hasDocumentPart(bytes)) {
            readParagraphs(bytes)
        } else {
            WordDocumentExtractionOutcome.NotAWordDocument()
        }
    }

    private fun archiveRefusal(bytes: ByteArray): WordDocumentExtractionOutcome? = try {
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            if (withinLimits(zip)) null else WordDocumentExtractionOutcome.TooLarge()
        }
    } catch (@Suppress("SwallowedException") malformed: IOException) {
        WordDocumentExtractionOutcome.NotAWordDocument()
    }

    /**
     * False as soon as the unpacked total or one entry's inflate ratio passes its limit. True for any archive within
     * the limits, an archive with no entries included; the caller then looks for the document part.
     */
    private fun withinLimits(zip: ZipInputStream): Boolean {
        val buffer = ByteArray(BUFFER_BYTES)
        var unpacked = 0L
        var entry = zip.nextEntry
        while (entry != null) {
            var entryBytes = 0L
            while (unpacked + entryBytes <= MAXIMUM_UNPACKED_BYTES) {
                val read = zip.read(buffer)
                if (read < 0) break
                entryBytes += read
            }
            unpacked += entryBytes
            if (unpacked > MAXIMUM_UNPACKED_BYTES || inflatesTooMuch(entry, entryBytes)) return false
            entry = zip.nextEntry
        }
        return true
    }

    /**
     * The same threshold POI applies. The compressed size is known only once an entry has been read to its end, which
     * [withinLimits] does before it asks.
     */
    private fun inflatesTooMuch(entry: ZipEntry, unpacked: Long): Boolean =
        entry.compressedSize > 0 && entry.compressedSize < unpacked * MINIMUM_INFLATE_RATIO

    private fun hasDocumentPart(bytes: ByteArray): Boolean = ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
        generateSequence { zip.nextEntry }.any { it.name == DOCUMENT_PART }
    }

    private fun readParagraphs(bytes: ByteArray): WordDocumentExtractionOutcome = try {
        XWPFDocument(ByteArrayInputStream(bytes)).use { document ->
            WordDocumentExtractionOutcome.Extracted(paragraphsOf(document))
        }
    } catch (@Suppress("SwallowedException") unreadable: IOException) {
        WordDocumentExtractionOutcome.NotAWordDocument()
    } catch (@Suppress("SwallowedException") unreadable: POIXMLException) {
        WordDocumentExtractionOutcome.NotAWordDocument()
    }

    private fun paragraphsOf(document: XWPFDocument): List<WordDocumentParagraph> {
        val found = mutableListOf<WordDocumentParagraph>()
        document.bodyElements.forEach { collect(it, found) }
        return found
    }

    private fun collect(element: IBodyElement, into: MutableList<WordDocumentParagraph>) {
        when (element) {
            is XWPFParagraph -> paragraphOf(element)?.let { into.add(it) }
            is XWPFTable -> element.rows.forEach { collectRow(it, into) }
        }
    }

    private fun collectRow(row: XWPFTableRow, into: MutableList<WordDocumentParagraph>) {
        row.tableCells.forEach { cell: XWPFTableCell -> cell.bodyElements.forEach { collect(it, into) } }
    }

    /**
     * The paragraph with its kind, or null for a paragraph with no text, which a résumé does not need.
     */
    private fun paragraphOf(paragraph: XWPFParagraph): WordDocumentParagraph? {
        val text = paragraph.text.trim()
        return if (text.isEmpty()) null else WordDocumentParagraph(text, styleOf(paragraph))
    }

    /**
     * A paragraph in a numbered list is a bullet. Title and heading are told by their style ids, which Word keeps the
     * same in every language.
     */
    private fun styleOf(paragraph: XWPFParagraph): WordParagraphStyle {
        val styleId = paragraph.style.orEmpty()
        return when {
            paragraph.numID != null -> WordParagraphStyle.Bullet
            styleId == TITLE_STYLE_ID -> WordParagraphStyle.Title
            styleId.startsWith(HEADING_STYLE_PREFIX) -> WordParagraphStyle.Heading
            else -> WordParagraphStyle.Body
        }
    }

    private companion object {
        const val MAXIMUM_INPUT_BYTES = 10 * 1024 * 1024
        const val MAXIMUM_UNPACKED_BYTES = 50L * 1024 * 1024
        const val MINIMUM_INFLATE_RATIO = 0.01
        const val BUFFER_BYTES = 8192
        const val DOCUMENT_PART = "word/document.xml"
        const val TITLE_STYLE_ID = "Title"
        const val HEADING_STYLE_PREFIX = "Heading"
    }
}
