package tallyvane.platform.worddocument

/**
 * Reads the paragraphs of a Word document that was uploaded or stored as bytes.
 *
 * Callers use this to import a résumé into the profile. It never throws for a bad file; the result says what was wrong.
 */
public interface WordDocumentTextExtractor {
    /**
     * Reads [bytes] as a DOCX file and returns its paragraphs, or the reason they could not be read.
     */
    public fun extract(bytes: ByteArray): WordDocumentExtractionOutcome
}
