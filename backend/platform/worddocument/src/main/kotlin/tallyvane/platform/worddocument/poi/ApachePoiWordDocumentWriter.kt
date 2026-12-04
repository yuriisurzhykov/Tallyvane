package tallyvane.platform.worddocument.poi

import org.apache.poi.xwpf.usermodel.XWPFAbstractNum
import org.apache.poi.xwpf.usermodel.XWPFDocument
import org.apache.poi.xwpf.usermodel.XWPFParagraph
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTAbstractNum
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STNumberFormat
import tallyvane.platform.worddocument.WordDocumentParagraph
import tallyvane.platform.worddocument.WordDocumentWriter
import tallyvane.platform.worddocument.WordParagraphStyle
import java.io.ByteArrayOutputStream
import java.math.BigInteger

/**
 * Builds a DOCX file with Apache POI from a blank document.
 *
 * A bullet is a real list with its own numbering definition, so a program that reads the file sees a list and not a
 * character typed in front of the text. Headings keep a Word heading style and are also bold, so they stand out
 * whether or not the reader knows the style.
 */
internal class ApachePoiWordDocumentWriter : WordDocumentWriter {
    override fun write(paragraphs: List<WordDocumentParagraph>): ByteArray = XWPFDocument().use { document ->
        val hasBullets = paragraphs.any { it.style == WordParagraphStyle.Bullet }
        val bulletId = if (hasBullets) bulletNumberOf(document) else null
        paragraphs.forEach { addParagraph(document, it, bulletId) }
        ByteArrayOutputStream().use { out ->
            document.write(out)
            out.toByteArray()
        }
    }

    /**
     * Defines one bullet list and returns the id a paragraph uses to join it.
     */
    private fun bulletNumberOf(document: XWPFDocument): BigInteger {
        val abstractNum = CTAbstractNum.Factory.newInstance()
        val level = abstractNum.addNewLvl()
        level.setIlvl(BigInteger.ZERO)
        level.addNewStart().setVal(BigInteger.ONE)
        level.addNewNumFmt().setVal(STNumberFormat.BULLET)
        level.addNewLvlText().setVal(BULLET_CHARACTER)
        val numbering = document.createNumbering()
        val abstractId = numbering.addAbstractNum(XWPFAbstractNum(abstractNum))
        return numbering.addNum(abstractId)
    }

    private fun addParagraph(document: XWPFDocument, paragraph: WordDocumentParagraph, bulletId: BigInteger?) {
        val target = document.createParagraph()
        when (paragraph.style) {
            WordParagraphStyle.Title -> titled(target, paragraph.text, TITLE_STYLE_ID, TITLE_FONT_SIZE)
            WordParagraphStyle.Heading -> titled(target, paragraph.text, HEADING_STYLE_ID, null)
            WordParagraphStyle.Bullet -> bulleted(target, paragraph.text, bulletId)
            WordParagraphStyle.Body -> target.createRun().setText(paragraph.text)
        }
    }

    private fun titled(target: XWPFParagraph, text: String, styleId: String, fontSize: Int?) {
        target.style = styleId
        val run = target.createRun()
        run.isBold = true
        if (fontSize != null) run.fontSize = fontSize
        run.setText(text)
    }

    private fun bulleted(target: XWPFParagraph, text: String, bulletId: BigInteger?) {
        target.numID = bulletId
        target.createRun().setText(text)
    }

    private companion object {
        const val BULLET_CHARACTER = "•"
        const val TITLE_STYLE_ID = "Title"
        const val HEADING_STYLE_ID = "Heading1"
        const val TITLE_FONT_SIZE = 24
    }
}
