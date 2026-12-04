package tallyvane.resumecontacts.infrastructure.masking

import tallyvane.platform.kernel.Secret
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import tallyvane.platform.llm.masking.PersonalValue
import tallyvane.platform.llm.masking.PersonalValueKind
import tallyvane.platform.llm.masking.PersonalValuesProvider
import tallyvane.resumecontacts.application.port.storage.ResumeContactDetailsRepository
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import kotlin.uuid.Uuid

/**
 * Hands the model layer the contact details an account filled in, so that the model never sees them.
 *
 * The name is offered whole and word by word, because people are often written as one of their words. Words of two
 * letters or fewer are left out, as they are too common in ordinary text to hide safely. The city is not offered.
 */
internal class ResumeContactPersonalValuesProvider(
    private val repository: ResumeContactDetailsRepository,
    private val bookkeeping: TransactionRunner,
) : PersonalValuesProvider {
    override suspend fun valuesOf(account: Uuid): List<PersonalValue> {
        val kept = bookkeeping.inTransaction { Verdict.Rollback(repository.find(account)) } ?: return emptyList()
        val telling = Telling()
        kept.writeTo(telling)
        return valuesFrom(telling.told.single())
    }

    private fun valuesFrom(fields: ResumeContactFields): List<PersonalValue> {
        val nameValues = fields.name?.let(::nameTexts).orEmpty().map {
            PersonalValue(Secret(it), PersonalValueKind.Name)
        }
        val others = listOfNotNull(
            fields.email?.let { PersonalValue(Secret(it), PersonalValueKind.Email) },
            fields.phone?.let { PersonalValue(Secret(it), PersonalValueKind.Phone) },
            fields.address?.let { PersonalValue(Secret(it), PersonalValueKind.Address) },
            fields.github?.let { PersonalValue(Secret(it), PersonalValueKind.Link) },
            fields.linkedin?.let { PersonalValue(Secret(it), PersonalValueKind.Link) },
        )
        return nameValues + others
    }

    private fun nameTexts(name: String): List<String> =
        listOf(name) + name.split(WHITESPACE).filter { it.length > MIN_WORD_LENGTH }

    override fun toString(): String = "ResumeContactPersonalValuesProvider(schema=resumecontacts)"

    /**
     * Gathers the details that [ResumeContactDetails.writeTo] tells, so that the values can be read off them.
     */
    private class Telling : ResumeContactDetails.Record {
        val told = mutableListOf<ResumeContactFields>()

        override fun details(account: Uuid, fields: ResumeContactFields) {
            told += fields
        }

        override fun toString(): String = "Telling"
    }

    private companion object {
        val WHITESPACE = Regex("""\s+""")

        /**
         * Words up to this length are not hidden: `Al` is too common to be a name.
         */
        const val MIN_WORD_LENGTH = 2
    }
}
