package tallyvane.platform.worddocument.factory

import tallyvane.platform.worddocument.WordDocumentTextExtractor
import tallyvane.platform.worddocument.WordDocumentWriter
import tallyvane.platform.worddocument.poi.ApachePoiWordDocumentTextExtractor
import tallyvane.platform.worddocument.poi.ApachePoiWordDocumentWriter

/**
 * The composition point for Word documents: the one place that decides which library reads and writes them.
 *
 * Features ask this factory for a reader or a writer and never name the library, so a change of library is made
 * here alone.
 */
public class WordDocumentFactory {
    /**
     * A reader that checks the file's size and unpacks it with Apache POI to read its paragraphs.
     */
    public fun extractor(): WordDocumentTextExtractor = ApachePoiWordDocumentTextExtractor()

    /**
     * A writer that builds the file with Apache POI from a blank document.
     */
    public fun writer(): WordDocumentWriter = ApachePoiWordDocumentWriter()
}
