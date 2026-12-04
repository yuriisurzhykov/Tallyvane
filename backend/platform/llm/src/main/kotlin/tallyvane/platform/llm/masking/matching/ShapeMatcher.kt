package tallyvane.platform.llm.masking.matching

import tallyvane.platform.llm.masking.PersonalValueKind

/**
 * Finds mail addresses and links by their shape, for the ones nobody listed.
 *
 * The shapes are kept as they were: an address needs a dot and a top-level part after its domain, and a link runs to
 * its last letter, digit or sign before a space, quote or backslash.
 */
internal class ShapeMatcher : ValueFinder {
    override fun findIn(text: String): List<FoundValue> =
        FoundValue.allIn(EMAIL, text, PersonalValueKind.Email) + FoundValue.allIn(LINK, text, PersonalValueKind.Link)

    override fun toString(): String = "ShapeMatcher"

    private companion object {
        /**
         * An address starts only at the beginning of a run of local-part characters, or after a JSON escape of a
         * backslash, a line break, tab, carriage return, backspace, form feed or unicode character. Starting inside a
         * run is refused at once, so a long run without a sign costs one scan, not one per character.
         */
        val EMAIL = Regex(
            """(?:(?<![A-Za-z0-9._%+\\-])|(?<=\\\\)|(?<=(?<!\\)\\[ntrbf])|(?<=\\u[0-9A-Fa-f]{4}))""" +
                """[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}""",
        )
        val LINK = Regex("""(?:https?://|www\.)[^\s"\\]*[\w/#=-]""", RegexOption.IGNORE_CASE)
    }
}
