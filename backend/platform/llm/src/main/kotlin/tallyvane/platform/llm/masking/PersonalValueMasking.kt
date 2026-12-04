package tallyvane.platform.llm.masking

/**
 * Replaces an account's personal values in the model's input with labels such as `[[email:1]]`, and puts them back
 * into the answer.
 *
 * One object serves one call, because it remembers which label stands for which value. Values the account has are
 * matched first, longest first. Mail addresses, links and phone numbers are then found by their shape, for the
 * values nobody listed. Input is JSON, so each value is also looked for in its JSON-escaped form.
 */
public class PersonalValueMasking(values: List<PersonalValue>) {
    private val forms: Map<String, Pair<String, PersonalValueKind>> = values
        .map { it.value.revealed() to it.kind }
        .filter { (raw, _) -> raw.length >= MIN_LENGTH }
        .flatMap { (raw, kind) ->
            listOf(raw, escapeForJson(raw)).distinct().map { form -> form.lowercase() to (raw to kind) }
        }
        .toMap()
    private val knownPattern: Regex? = forms.keys
        .sortedByDescending { it.length }
        .takeIf { it.isNotEmpty() }
        ?.let { keys -> Regex(keys.joinToString("|") { Regex.escape(it) }, RegexOption.IGNORE_CASE) }
    private val labelOfValue = mutableMapOf<String, String>()
    private val valueOfLabel = mutableMapOf<String, String>()
    private val countOfKind = mutableMapOf<PersonalValueKind, Int>()

    /**
     * [text] with every personal value replaced by its label. The same value always gets the same label.
     */
    public fun mask(text: String): String {
        val known = knownPattern?.replace(text) { match ->
            val (raw, kind) = forms[match.value.lowercase()] ?: return@replace match.value
            labelFor(raw, kind)
        } ?: text
        val byMail = replaceFound(known, EMAIL, PersonalValueKind.Email)
        val byLink = replaceFound(byMail, LINK, PersonalValueKind.Link)
        return replaceFound(byLink, PHONE, PersonalValueKind.Phone)
    }

    /**
     * [text] with each label put back as its value, escaped for JSON. A label this object did not make stays
     * as it is.
     */
    public fun unmask(text: String): String = LABEL.replace(text) { match ->
        valueOfLabel[match.value]?.let { escapeForJson(it) } ?: match.value
    }

    /**
     * Whether [text] still holds one of the values, ignoring case. Labels are not counted, as a label can contain
     * a word that is also a name.
     */
    public fun leaksIn(text: String): Boolean {
        val visible = LABEL.replace(text, " ")
        return knownPattern?.containsMatchIn(visible) == true
    }

    private fun replaceFound(text: String, pattern: Regex, kind: PersonalValueKind): String =
        pattern.replace(text) { match ->
            if (kind == PersonalValueKind.Phone && !isPhoneNumber(match.value)) {
                match.value
            } else {
                labelFor(match.value, kind)
            }
        }

    /**
     * A run of digits is a phone number when it has at least seven digits. `2021-2023` is a period, not one.
     */
    private fun isPhoneNumber(candidate: String): Boolean {
        if (PERIOD.matches(candidate.trimStart('+', '('))) return false
        return candidate.count { it in '0'..'9' } >= PHONE_DIGITS
    }

    private fun labelFor(raw: String, kind: PersonalValueKind): String = labelOfValue.getOrPut(raw.lowercase()) {
        val number = (countOfKind[kind] ?: 0) + 1
        countOfKind[kind] = number
        "[[${kind.name.lowercase()}:$number]]".also { valueOfLabel[it] = raw }
    }

    override fun toString(): String = "PersonalValueMasking(labels=${valueOfLabel.size})"

    private companion object {
        /**
         * Shorter values are too common in ordinary words to be replaced safely.
         */
        const val MIN_LENGTH = 3

        /**
         * A phone number has at least this many digits; fewer is a count, a year or an amount.
         */
        const val PHONE_DIGITS = 7

        val LABEL = Regex("""\[\[[a-z]+:\d+]]""")
        val EMAIL = Regex("""[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}""")
        val LINK = Regex("""(?:https?://|www\.)[^\s"\\]*[\w/#=-]""", RegexOption.IGNORE_CASE)
        val PHONE = Regex("""\+?\(?\d[\d ()+-]*\d""")
        val PERIOD = Regex("""\d{4}\s*-\s*\d{4}""")

        /**
         * JSON escapes a quote and a backslash, which are the only characters a value can carry that need it here.
         */
        fun escapeForJson(raw: String): String = raw.replace("\\", "\\\\").replace("\"", "\\\"")
    }
}
