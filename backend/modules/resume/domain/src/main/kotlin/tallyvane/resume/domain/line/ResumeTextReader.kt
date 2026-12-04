package tallyvane.resume.domain.line

/**
 * Reads the text of a resume line the way the experience module reads a quote: the figures it states and the names it
 * mentions. Both policies that check a line use it, so they agree on what a number or a name is.
 *
 * Numbers are digits only and thousands may be grouped. Names are matched as whole words and without regard to case.
 */
internal class ResumeTextReader {
    /**
     * Each number of [text] as it is written, digits only and grouping removed, with its value.
     */
    fun figuresIn(text: String): List<Pair<String, Double>> {
        val ungrouped = GROUPED.replace(text) { grouped -> grouped.value.filter { it.isDigit() } }
        return DIGIT_RUN.findAll(ungrouped)
            .filterNot { run -> ungrouped.getOrNull(run.range.first - 1)?.isLetter() == true }
            .flatMap { run -> NUMBER.findAll(run.value) }
            .map { match -> match.value to match.value.replace(',', '.').toDouble() }
            .toList()
    }

    /**
     * Whether [name] occurs in [text] as a whole word, ignoring case. A blank name never occurs.
     */
    fun mentions(text: String, name: String): Boolean {
        val trimmed = name.trim()
        val pattern = Regex(WORD_BEFORE + Regex.escape(trimmed) + WORD_AFTER, RegexOption.IGNORE_CASE)
        return trimmed.isNotEmpty() && pattern.containsMatchIn(text)
    }

    /**
     * Whether [fact] names [name]: its English text mentions it as a whole word, or one of its technologies is it,
     * ignoring case.
     */
    fun namesFact(fact: ResumeSourceFact, name: String): Boolean =
        mentions(fact.englishText, name) || fact.technologies.any { it.equals(name.trim(), ignoreCase = true) }

    override fun toString(): String = "ResumeTextReader"

    private companion object {
        const val WORD_BEFORE = """(?<![\p{L}\p{N}])"""
        const val WORD_AFTER = """(?![\p{L}\p{N}])"""

        // Three digits behind a space, a non-breaking space, a narrow one or a comma: `2 000 000` is one number.
        val GROUPED = Regex("""(?<!\d)(?<!\d[.,])[1-9]\d{0,2}([   ,])\d{3}(?:\1\d{3})*(?!\d)""")
        val DIGIT_RUN = Regex("""\d+(?:[.,]\d+)*""")
        val NUMBER = Regex("""\d+(?:[.,]\d+)?""")
    }
}
