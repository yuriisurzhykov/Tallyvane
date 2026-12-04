package tallyvane.resumecontacts.domain.details

import kotlin.uuid.Uuid

/**
 * The contact details an account puts in the header of its résumé. Every field is optional, and the set is kept
 * once per account. The details are never sent to the language model.
 *
 * [of] tidies the fields when they are first given. [restore] trusts what storage gives back, so a value read from
 * the database is the value that was saved.
 */
public class ResumeContactDetails private constructor(
    private val account: Uuid,
    private val fields: ResumeContactFields,
) {
    /**
     * Whether these details belong to [account].
     */
    public fun isOf(account: Uuid): Boolean = this.account == account

    /**
     * Every reason these details cannot be kept, each at most once per field and reason; empty when they can.
     */
    public fun violations(): List<ResumeContactDetailsViolation> =
        namedFields().flatMap { (field, value) -> violationsOf(field, value) }

    /**
     * Tells [record] the account and its fields, so that the caller can keep them.
     */
    public fun writeTo(record: Record) {
        record.details(account, fields)
    }

    private fun namedFields(): List<Pair<String, String?>> = listOf(
        NAME to fields.name,
        EMAIL to fields.email,
        PHONE to fields.phone,
        CITY to fields.city,
        ADDRESS to fields.address,
        GITHUB to fields.github,
        LINKEDIN to fields.linkedin,
    )

    private fun violationsOf(field: String, value: String?): List<ResumeContactDetailsViolation> = buildList {
        if (value != null && value.length > MAX_LENGTH) add(ResumeContactDetailsViolation(field, TOO_LONG))
        if (field == EMAIL && value != null && !value.contains('@')) {
            add(ResumeContactDetailsViolation(field, NOT_AN_EMAIL))
        }
    }

    override fun equals(other: Any?): Boolean =
        other is ResumeContactDetails && other.account == account && other.fields == fields

    override fun hashCode(): Int = listOf(account, fields).hashCode()

    override fun toString(): String = "ResumeContactDetails($account)"

    /**
     * Receives what [ResumeContactDetails.writeTo] tells.
     */
    public interface Record {
        public fun details(account: Uuid, fields: ResumeContactFields)
    }

    public companion object {
        /**
         * Details as a person gave them: each field trimmed, and a field that is blank or empty becomes absent.
         */
        public fun of(account: Uuid, raw: ResumeContactFields): ResumeContactDetails =
            ResumeContactDetails(account, raw.tidied())

        /**
         * Details as storage holds them, with no change to the fields.
         */
        public fun restore(account: Uuid, fields: ResumeContactFields): ResumeContactDetails =
            ResumeContactDetails(account, fields)

        private fun ResumeContactFields.tidied(): ResumeContactFields = ResumeContactFields(
            name = name.tidy(),
            email = email.tidy(),
            phone = phone.tidy(),
            city = city.tidy(),
            address = address.tidy(),
            github = github.tidy(),
            linkedin = linkedin.tidy(),
        )

        private fun String?.tidy(): String? = this?.trim()?.ifEmpty { null }

        private const val NAME = "name"
        private const val EMAIL = "email"
        private const val PHONE = "phone"
        private const val CITY = "city"
        private const val ADDRESS = "address"
        private const val GITHUB = "github"
        private const val LINKEDIN = "linkedin"
        private const val TOO_LONG = "too_long"
        private const val NOT_AN_EMAIL = "not_an_email"
        private const val MAX_LENGTH = 200
    }
}
