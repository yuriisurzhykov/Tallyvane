package tallyvane.platform.llm.masking.matching

import tallyvane.platform.llm.masking.PersonalValueKind

/**
 * Finds phone numbers in a text by their shape, for the numbers nobody listed.
 *
 * Two shapes count. A run of at least seven digits is a phone when it shows a sign of one: a leading plus, a bracket,
 * a hyphen, or ten digits in a row; a period such as `2021-2023` is set aside first. A run that starts with a plus may
 * also have dots between its digits, as in `+44.20.7946.0958`. A North American number in groups of three, three and
 * four, separated by a space or a dot and with an optional leading `1`, is a phone too, so `206 555 0100` is hidden
 * while a count such as `2 000 000` is not. A digit touching either end of a match means a longer number, so nothing
 * is found there.
 */
internal class PhoneNumberShape : ValueFinder {
    override fun findIn(text: String): List<FoundValue> = runsIn(RUN, text) + runsIn(PLUS_RUN, text) + groupsIn(text)

    private fun runsIn(pattern: Regex, text: String): List<FoundValue> = pattern.findAll(text).mapNotNull { match ->
        val candidate = match.value.trimEnd { it !in '0'..'9' }
        if (looksLikePhone(candidate)) {
            FoundValue(match.range.first, match.range.first + candidate.length, candidate, PersonalValueKind.Phone)
        } else {
            null
        }
    }.toList()

    private fun groupsIn(text: String): List<FoundValue> = FoundValue.allIn(GROUPED, text, PersonalValueKind.Phone)

    private fun looksLikePhone(candidate: String): Boolean {
        val rest = PERIOD.replace(candidate, " ")
        if (rest.count { it in '0'..'9' } < MIN_DIGITS) return false
        return rest.trimStart().startsWith("+") || rest.any { it in SIGNS } || TEN_IN_A_ROW.containsMatchIn(rest)
    }

    override fun toString(): String = "PhoneNumberShape"

    private companion object {
        /**
         * A phone number has at least this many digits; fewer is a count, a year or an amount.
         */
        const val MIN_DIGITS = 7

        /**
         * The brackets and the hyphen that a phone number is written with and a count is not.
         */
        const val SIGNS = "()-"

        val RUN = Regex("""(?<!\d)\+?\(?\d[\d\p{Zs}()+\-]*""")
        val PLUS_RUN = Regex("""(?<!\d)\+[\d\p{Zs}().+\-]*""")
        val GROUPED = Regex("""(?<!\d)(?:1[\p{Zs}.])?\d{3}[\p{Zs}.]\d{3}[\p{Zs}.]\d{4}(?!\d)""")
        val PERIOD = Regex("""\d{4}\s*-\s*\d{4}""")
        val TEN_IN_A_ROW = Regex("""\d{10,}""")
    }
}
