package tallyvane.platform.llm.masking.matching

import tallyvane.platform.kernel.Secret
import tallyvane.platform.llm.masking.PersonalValue
import tallyvane.platform.llm.masking.PersonalValueKind

/**
 * Finds the account's own phone number in every writing it can have: with spaces, dots, brackets or hyphens between
 * its digits, with the country code `+1` or without it.
 *
 * A number saved with `+1` is also looked for without the code, and a ten-digit number saved without a sign also with
 * a leading `1`, because the account may have typed either. Other countries are looked for as all their digits. A
 * digit touching either end of a match means a longer number, so it is not found.
 */
internal class SavedPhoneMatcher(saved: PersonalValue) : ValueFinder {
    private val pattern: Regex? = buildPattern(saved.value)

    override fun findIn(text: String): List<FoundValue> =
        pattern?.let { FoundValue.allIn(it, text, PersonalValueKind.Phone) }.orEmpty()

    private fun buildPattern(number: Secret): Regex? {
        val forms = digitForms(number.revealed())
        if (forms.isEmpty()) return null
        val alternatives = forms.joinToString("|") { writtenAs(it) }
        return Regex("$DIGIT_BEFORE(?:$alternatives)$DIGIT_AFTER")
    }

    private fun digitForms(number: String): List<String> {
        val digits = number.filter { it in '0'..'9' }
        val trimmed = number.trim()
        return when {
            digits.length < MIN_SAVED_DIGITS -> emptyList()
            trimmed.startsWith("+1") && digits.length == NORTH_AMERICAN_DIGITS -> listOf(digits, digits.drop(1))
            !trimmed.startsWith("+") && digits.length == NORTH_AMERICAN_LOCAL_DIGITS -> listOf(digits, "1$digits")
            else -> listOf(digits)
        }
    }

    /**
     * The digits as text may write them: an optional plus and bracket before the first digit, and any separator
     * between two digits.
     */
    private fun writtenAs(digits: String): String =
        digits.toList().joinToString(separator = SEPARATORS, prefix = """\+?\(?""")

    override fun toString(): String = "SavedPhoneMatcher"

    private companion object {
        /**
         * A saved value with fewer digits is a short code, and hiding every place it occurs would hide ordinary text.
         */
        const val MIN_SAVED_DIGITS = 3
        const val NORTH_AMERICAN_DIGITS = 11
        const val NORTH_AMERICAN_LOCAL_DIGITS = 10

        /**
         * Any separator people put between the digits of a number, including none. Unicode spaces and dashes are
         * included, because numbers copied from web pages use a no-break space or an en dash.
         */
        const val SEPARATORS = """[\s\p{Zs}().\p{Pd}]*"""
        const val DIGIT_BEFORE = """(?<!\d)"""
        const val DIGIT_AFTER = """(?!\d)"""
    }
}
