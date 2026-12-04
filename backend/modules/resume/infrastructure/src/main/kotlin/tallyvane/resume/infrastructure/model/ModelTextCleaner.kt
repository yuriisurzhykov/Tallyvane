package tallyvane.resume.infrastructure.model

/**
 * Removes what the model's text must not carry into a resume: control and format characters, such as a right-to-left
 * override that would turn the text around on the page, and lone surrogates that no font can show. Line breaks and
 * tabs become spaces, so a line stays one line.
 */
internal class ModelTextCleaner {
    /**
     * [text] without the characters that must not be kept.
     */
    fun clean(text: String): String {
        val spaced = text.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ')
        return spaced.filterIndexed { index, _ -> isKept(spaced, index) }
    }

    private fun isKept(text: String, index: Int): Boolean {
        val char = text[index]
        return when {
            char.isHighSurrogate() -> index + 1 < text.length && text[index + 1].isLowSurrogate()
            char.isLowSurrogate() -> index > 0 && text[index - 1].isHighSurrogate()
            else -> !isControlOrFormat(char)
        }
    }

    private fun isControlOrFormat(char: Char): Boolean {
        val type = Character.getType(char)
        return type == Character.CONTROL.toInt() || type == Character.FORMAT.toInt()
    }

    override fun toString(): String = "ModelTextCleaner"
}
