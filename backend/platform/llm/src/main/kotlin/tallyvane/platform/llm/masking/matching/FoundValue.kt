package tallyvane.platform.llm.masking.matching

import tallyvane.platform.llm.masking.PersonalValueKind

/**
 * A personal value found in a text: where it starts and ends, the writing it has there, and what it is.
 *
 * The writing is kept so that a label can be put back as exactly the text it replaced. The string form names the
 * kind and the range only.
 */
internal data class FoundValue(val start: Int, val end: Int, val text: String, val kind: PersonalValueKind) {
    override fun toString(): String = "FoundValue($kind, $start..$end)"

    companion object {
        /**
         * Every match of [pattern] in [text], each as a found value of [kind].
         */
        fun allIn(pattern: Regex, text: String, kind: PersonalValueKind): List<FoundValue> =
            pattern.findAll(text).map { FoundValue(it.range.first, it.range.last + 1, it.value, kind) }.toList()
    }
}
