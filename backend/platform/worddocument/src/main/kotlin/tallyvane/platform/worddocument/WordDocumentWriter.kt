package tallyvane.platform.worddocument

/**
 * Builds a DOCX file from paragraphs, for a résumé downloaded by its owner.
 *
 * The file is plain on purpose: one font, no tables and no columns, because programs that screen applications read it.
 */
public interface WordDocumentWriter {
    /**
     * Returns the bytes of a DOCX file holding [paragraphs] in the given order.
     */
    public fun write(paragraphs: List<WordDocumentParagraph>): ByteArray
}
