package tallyvane.platform.webpage.html

import kotlin.text.RegexOption.DOT_MATCHES_ALL
import kotlin.text.RegexOption.IGNORE_CASE

/**
 * Turns an HTML page into the text a person would see when reading it.
 *
 * Scripts, styles and noscript blocks are dropped together with their content, so no code reaches the
 * text. Block-level tags become line breaks so paragraphs and list items stay apart. The parsing is a
 * deliberate pattern match, not a full HTML parser: it needs no new library and only has to leave out
 * what a reader never sees.
 */
internal class VisibleTextExtraction {
    /**
     * The visible text of [html], with entities decoded and runs of blank lines collapsed.
     */
    fun textOf(html: String): String {
        val withoutComments = COMMENT.replace(html, "")
        val withoutHidden = HIDDEN_ELEMENT.replace(withoutComments, "")
        val withLineBreaks = BLOCK_BOUNDARY.replace(withoutHidden, "\n")
        val withoutTags = ANY_TAG.replace(withLineBreaks, "")
        return tidy(ENTITY.replace(withoutTags) { decodedOrOriginal(it) })
    }

    private fun decodedOrOriginal(match: MatchResult): String {
        val name = match.groupValues[1]
        val decoded =
            when {
                name.startsWith("#x", ignoreCase = true) -> codePointText(name.drop(2), HEXADECIMAL)
                name.startsWith("#") -> codePointText(name.drop(1), DECIMAL)
                else -> NAMED_ENTITIES[name.lowercase()]
            }
        return decoded ?: match.value
    }

    private fun codePointText(digits: String, radix: Int): String? = digits
        .toIntOrNull(radix)
        ?.takeIf { it != 0 && Character.isValidCodePoint(it) }
        ?.let { String(Character.toChars(it)) }

    private fun tidy(text: String): String {
        val lines = text.lines().map { HORIZONTAL_SPACE.replace(it, " ").trim() }
        val collapsed =
            lines.filterIndexed { index, line ->
                line.isNotEmpty() || (index > 0 && lines[index - 1].isNotEmpty())
            }
        return collapsed.joinToString("\n").trim()
    }

    override fun toString(): String = "VisibleTextExtraction"

    private companion object {
        val COMMENT = Regex("<!--.*?-->", DOT_MATCHES_ALL)
        val HIDDEN_ELEMENT =
            Regex(
                "<(script|style|noscript)\\b[^>]*>.*?(</\\1\\s*>|\\z)",
                setOf(IGNORE_CASE, DOT_MATCHES_ALL),
            )
        val BLOCK_BOUNDARY =
            Regex(
                "</?(address|article|aside|blockquote|br|dd|div|dl|dt|figcaption|figure|footer|form|h[1-6]|header|hr|" +
                    "li|main|nav|ol|p|pre|section|table|td|th|tr|ul)\\b[^>]*>",
                IGNORE_CASE,
            )
        val ANY_TAG = Regex("<[a-zA-Z/!][^>]*>")
        val ENTITY = Regex("&(#[xX][0-9a-fA-F]+|#[0-9]+|amp|lt|gt|quot|nbsp);", IGNORE_CASE)
        val HORIZONTAL_SPACE = Regex("[ \\t\\f\\r\\u00A0]+")
        val NAMED_ENTITIES = mapOf("amp" to "&", "lt" to "<", "gt" to ">", "quot" to "\"", "nbsp" to " ")
        const val HEXADECIMAL = 16
        const val DECIMAL = 10
    }
}
