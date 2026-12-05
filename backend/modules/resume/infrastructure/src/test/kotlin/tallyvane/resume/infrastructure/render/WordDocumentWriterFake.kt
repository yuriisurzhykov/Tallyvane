package tallyvane.resume.infrastructure.render

import tallyvane.platform.worddocument.WordDocumentParagraph
import tallyvane.platform.worddocument.WordDocumentWriter

/**
 * A writer that keeps the paragraphs of every call instead of building a file, so a spec can read their order and
 * style.
 *
 * The paragraphs of each call are added to [calls] in the order they were given.
 */
class WordDocumentWriterFake : WordDocumentWriter {
    val calls = mutableListOf<List<WordDocumentParagraph>>()

    override fun write(paragraphs: List<WordDocumentParagraph>): ByteArray {
        calls.add(paragraphs)
        return ByteArray(0)
    }
}
