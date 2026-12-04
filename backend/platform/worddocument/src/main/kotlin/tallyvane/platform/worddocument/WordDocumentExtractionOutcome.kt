package tallyvane.platform.worddocument

/**
 * What reading a Word file produced: its paragraphs, or the reason it was refused.
 *
 * A file that is not usable is an expected answer, so it is a value rather than an exception. The outcomes carry no
 * message, because a message would be written for a person and this port is read by code.
 */
public sealed interface WordDocumentExtractionOutcome {
    /**
     * The paragraphs of the document, in the order they appear, tables included.
     */
    public class Extracted(public val paragraphs: List<WordDocumentParagraph>) : WordDocumentExtractionOutcome {
        override fun equals(other: Any?): Boolean = other is Extracted && other.paragraphs == paragraphs

        override fun hashCode(): Int = paragraphs.hashCode()

        override fun toString(): String = "Extracted(paragraphs=${paragraphs.size})"
    }

    /**
     * The bytes are not a Word document: not a zip archive, or one without the main document part.
     */
    public class NotAWordDocument : WordDocumentExtractionOutcome {
        override fun equals(other: Any?): Boolean = other is NotAWordDocument

        override fun hashCode(): Int = javaClass.hashCode()

        override fun toString(): String = "NotAWordDocument"
    }

    /**
     * The file is larger than the reader accepts, either as sent or once unpacked. A small file that unpacks to a
     * large one is refused the same way.
     */
    public class TooLarge : WordDocumentExtractionOutcome {
        override fun equals(other: Any?): Boolean = other is TooLarge

        override fun hashCode(): Int = javaClass.hashCode()

        override fun toString(): String = "TooLarge"
    }
}
