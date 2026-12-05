package tallyvane.resume.infrastructure.render

/**
 * Makes a person's text safe to put into an XML part of a Word file. XML 1.0 forbids some characters, and one of them
 * makes the whole file unreadable, so they are removed here before the text reaches the writer.
 *
 * Line breaks and tabs become spaces, so a paragraph stays one line. A pair of surrogates that forms a character such
 * as an emoji is kept, while a lone surrogate, which no XML parser accepts, is removed.
 */
internal class XmlTextSanitizer {
    /**
     * [text] without the characters XML 1.0 forbids, with every line break and tab replaced by a space.
     */
    fun sanitize(text: String): String {
        val spaced = text.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ')
        return spaced.filterIndexed { index, _ -> isKept(spaced, index) }
    }

    private fun isKept(text: String, index: Int): Boolean {
        val char = text[index]
        return when {
            char.isHighSurrogate() -> index + 1 < text.length && text[index + 1].isLowSurrogate()
            char.isLowSurrogate() -> index > 0 && text[index - 1].isHighSurrogate()
            else -> isAllowedChar(char)
        }
    }

    private fun isAllowedChar(char: Char): Boolean =
        char >= ' ' && char.code != NON_CHARACTER_FFFE && char.code != NON_CHARACTER_FFFF

    override fun toString(): String = "XmlTextSanitizer"

    private companion object {
        // The two non-characters of the Unicode plane 0 that XML 1.0 forbids, kept as numbers in the source.
        const val NON_CHARACTER_FFFE = 0xFFFE
        const val NON_CHARACTER_FFFF = 0xFFFF
    }
}
