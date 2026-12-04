package tallyvane.platform.llm.masking.matching

import tallyvane.platform.llm.masking.PersonalValue

/**
 * Finds one value the account has, such as a name or an address, as a whole word, in its own writing and in its
 * JSON-escaped writing.
 *
 * A value that touches a letter or a digit is part of a longer word, so it is not found there. A JSON escape of a
 * line break, tab, carriage return, backspace or form feed, or of a `\uXXXX` character, counts as an edge, because
 * `\nAda` in JSON is a line break and then the name.
 */
internal class KnownTextMatcher(private val saved: PersonalValue) : ValueFinder {
    private val pattern: Regex? = buildPattern(saved.value.revealed())

    override fun findIn(text: String): List<FoundValue> =
        pattern?.let { FoundValue.allIn(it, text, saved.kind) }.orEmpty()

    private fun buildPattern(raw: String): Regex? {
        if (raw.length < MIN_LENGTH) return null
        val writings = listOf(raw, escapeForJson(raw)).distinct().sortedByDescending { it.length }
        val alternatives = writings.joinToString("|") { Regex.escape(it) }
        return Regex("$WORD_START(?:$alternatives)$WORD_END", RegexOption.IGNORE_CASE)
    }

    /**
     * JSON escapes a quote and a backslash, the only characters a value can carry that JSON writes differently.
     */
    private fun escapeForJson(raw: String): String = raw.replace("\\", "\\\\").replace("\"", "\\\"")

    override fun toString(): String = "KnownTextMatcher(${saved.kind})"

    private companion object {
        /**
         * Shorter values are too common in ordinary words to be replaced safely.
         */
        const val MIN_LENGTH = 3

        const val WORD_START = """(?:(?<![\p{L}\p{N}])|(?<=\\[ntrbf])|(?<=\\u[0-9A-Fa-f]{4}))"""
        const val WORD_END = """(?![\p{L}\p{N}])"""
    }
}
