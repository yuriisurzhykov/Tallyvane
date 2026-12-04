package tallyvane.resume.application.flow

import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/**
 * Writes the period of a workplace as the résumé shows it, and orders workplaces by their start. A month reads as
 * `Mar 2021`, a bare year as `2020`; an unknown end is not written and `Present` is never invented.
 */
public class ResumePeriodText {
    /**
     * The period from [started] to [ended], both in the form the experience keeps (`YYYY-MM` or `YYYY`). A part that is
     * missing or unreadable is left out.
     */
    public fun of(started: String?, ended: String?): String =
        listOfNotNull(textOf(started), textOf(ended)).joinToString(SEPARATOR)

    /**
     * The first month the start [text] covers, a bare year counting from its January; null when the start is unknown.
     */
    public fun startOf(text: String?): YearMonth? = when {
        text == null -> null
        MONTH.matches(text) -> YearMonth.parse(text)
        YEAR.matches(text) -> YearMonth.of(text.toInt(), FIRST_MONTH)
        else -> null
    }

    private fun textOf(text: String?): String? = when {
        text == null -> null
        MONTH.matches(text) -> YearMonth.parse(text).let { "${monthName(it)} ${it.year}" }
        YEAR.matches(text) -> text
        else -> null
    }

    private fun monthName(month: YearMonth): String = month.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)

    override fun toString(): String = "ResumePeriodText"

    private companion object {
        const val SEPARATOR = " \u2013 "
        const val FIRST_MONTH = 1
        val MONTH = Regex("[0-9]{4}-(0[1-9]|1[0-2])")
        val YEAR = Regex("[0-9]{4}")
    }
}
