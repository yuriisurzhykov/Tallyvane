package tallyvane.platform.http.city

/**
 * The city a request was sent from, as the edge names it. It is kept short, and its text never appears
 * in [toString], so logs record only its size.
 */
public class ClientCity private constructor(public val name: String) {
    override fun equals(other: Any?): Boolean = other is ClientCity && other.name == name

    override fun hashCode(): Int = name.hashCode()

    override fun toString(): String = "ClientCity(length=${name.length})"

    public companion object {
        private const val LIMIT_CODE_POINTS = 80

        /**
         * The city in [raw] without control characters, trimmed and capped at 80 code points, or null when
         * nothing is left. A cap by code points keeps a character made of two UTF-16 units whole.
         */
        public fun of(raw: String?): ClientCity? = raw
            ?.filterNot { it.isISOControl() }
            ?.trim()
            ?.let { capped(it) }
            ?.takeIf { it.isNotEmpty() }
            ?.let { ClientCity(it) }

        private fun capped(text: String): String {
            val count = text.codePointCount(0, text.length)
            return text.substring(0, text.offsetByCodePoints(0, minOf(count, LIMIT_CODE_POINTS)))
        }
    }
}
