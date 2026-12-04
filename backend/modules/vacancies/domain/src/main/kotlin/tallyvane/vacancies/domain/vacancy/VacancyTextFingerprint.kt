package tallyvane.vacancies.domain.vacancy

import java.security.MessageDigest

/**
 * A SHA-256 fingerprint of a vacancy text, taken after blanks are collapsed and letters are lowered. The same vacancy
 * pasted twice, with other spacing or capitals, gets the same fingerprint, so it is kept once per account.
 */
public class VacancyTextFingerprint private constructor(private val value: String) {
    /**
     * The fingerprint as lowercase hexadecimal, the form storage keeps.
     */
    public fun hex(): String = value

    override fun equals(other: Any?): Boolean = other is VacancyTextFingerprint && other.value == value

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = "VacancyTextFingerprint"

    public companion object {
        /**
         * The fingerprint of [text] as a person wrote it.
         */
        public fun of(text: String): VacancyTextFingerprint {
            val normal = text.replace(BLANKS, " ").trim().lowercase()
            val digest = MessageDigest.getInstance(ALGORITHM).digest(normal.toByteArray(Charsets.UTF_8))
            val hex = digest.joinToString("") { (it.toInt() and 0xff).toString(RADIX).padStart(2, '0') }
            return VacancyTextFingerprint(hex)
        }

        /**
         * The fingerprint storage gave back, as it was kept.
         */
        public fun restore(hex: String): VacancyTextFingerprint = VacancyTextFingerprint(hex)

        private val BLANKS = Regex("\\s+")
        private const val ALGORITHM = "SHA-256"
        private const val RADIX = 16
    }
}
