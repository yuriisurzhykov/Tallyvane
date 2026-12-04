package tallyvane.experience.domain.workplace

/**
 * Reads and writes the text form of a [WorkMonth]: `YYYY-MM` for a month, `YYYY` for a bare year. Any other text, and a
 * bare year outside 1900 to 2099, reads as no date at all.
 */
public class WorkMonthText {
    /**
     * The date [text] says, or null when [text] is missing or is in neither form. Strict on purpose: no spaces, no
     * days, nothing more than the form.
     */
    public fun read(text: String?): WorkMonth? = if (text == null || text.length > MAX_LENGTH) null else readForm(text)

    /**
     * The text form of [month]: `YYYY-MM`, or `YYYY` when only the year is known.
     */
    public fun write(month: WorkMonth): String {
        val year = month.year.toString().padStart(YEAR_LENGTH, '0')
        return month.month?.let { "$year-${it.toString().padStart(MONTH_LENGTH, '0')}" } ?: year
    }

    private fun readForm(text: String): WorkMonth? = when {
        MONTH.matches(text) -> WorkMonth.ofMonth(
            text.substring(0, YEAR_LENGTH).toInt(),
            text.substring(MONTH_AT).toInt(),
        )

        YEAR.matches(text) -> text.toInt().takeIf { it in FIRST_YEAR..LAST_YEAR }?.let { WorkMonth.ofYear(it) }
        else -> null
    }

    override fun toString(): String = "WorkMonthText"

    private companion object {
        const val YEAR_LENGTH = 4
        const val MONTH_LENGTH = 2
        const val MONTH_AT = YEAR_LENGTH + 1
        const val MAX_LENGTH = MONTH_AT + MONTH_LENGTH
        const val FIRST_YEAR = 1900
        const val LAST_YEAR = 2099
        val MONTH = Regex("""\d{4}-(0[1-9]|1[0-2])""")
        val YEAR = Regex("""\d{4}""")
    }
}
