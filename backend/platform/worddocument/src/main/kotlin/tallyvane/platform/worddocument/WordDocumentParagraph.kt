package tallyvane.platform.worddocument

/**
 * One paragraph of a Word document: its text and its kind.
 *
 * Equal when text and kind are equal. The text is a person's words, so [toString] shows only the kind and the length.
 */
public class WordDocumentParagraph(public val text: String, public val style: WordParagraphStyle) {
    override fun equals(other: Any?): Boolean =
        other is WordDocumentParagraph && other.text == text && other.style == style

    override fun hashCode(): Int = 31 * text.hashCode() + style.hashCode()

    override fun toString(): String = "WordDocumentParagraph(style=$style, length=${text.length})"
}
