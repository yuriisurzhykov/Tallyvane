package tallyvane.resumecontacts.application.usecase.save

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.resumecontacts.application.model.PhoneNumberReading
import tallyvane.resumecontacts.application.port.phone.PhoneNumberReader
import tallyvane.resumecontacts.application.port.storage.ResumeContactDetailsRepository
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactDetailsViolation
import tallyvane.resumecontacts.domain.details.ResumeContactFields

/**
 * Replaces a person's contact details, or refuses them with what is wrong with them.
 */
public interface SaveResumeContactDetailsUseCase : UseCase {
    public suspend fun save(request: SaveResumeContactDetailsRequest): SaveResumeContactDetailsOutcome

    /**
     * Reads the phone number and checks the details first, and only a valid set opens a transaction and keeps the
     * details in it. A refusal opens no transaction, so nothing is written for it.
     */
    public class SaveResumeContactDetails(
        private val details: ResumeContactDetailsRepository,
        private val transactions: TransactionRunner,
        private val phones: PhoneNumberReader,
    ) : SaveResumeContactDetailsUseCase {
        override suspend fun save(request: SaveResumeContactDetailsRequest): SaveResumeContactDetailsOutcome {
            val typedPhone = request.fields.phone?.trim()?.ifEmpty { null }
            val reading = typedPhone?.let { phones.read(it, DEFAULT_REGION) }
            val made = ResumeContactDetails.of(request.account, fieldsWithPhone(request.fields, reading, typedPhone))
            val violations = made.violations() + listOfNotNull(phoneViolation(reading))
            if (violations.isNotEmpty()) {
                return SaveResumeContactDetailsOutcome.Failed.InvalidFields(violations)
            }
            return transactions.inTransaction {
                details.save(made)
                Verdict.Commit(SaveResumeContactDetailsOutcome.Saved(made))
            }
        }

        private fun fieldsWithPhone(
            fields: ResumeContactFields,
            reading: PhoneNumberReading?,
            typedPhone: String?,
        ): ResumeContactFields = ResumeContactFields(
            name = fields.name,
            email = fields.email,
            phone = if (reading is PhoneNumberReading.Read) reading.international else typedPhone,
            city = fields.city,
            address = fields.address,
            github = fields.github,
            linkedin = fields.linkedin,
        )

        private fun phoneViolation(reading: PhoneNumberReading?): ResumeContactDetailsViolation? =
            if (reading is PhoneNumberReading.Unreadable) {
                ResumeContactDetailsViolation(PHONE_FIELD, PHONE_CANNOT_BE_READ)
            } else {
                null
            }

        override fun toString(): String = "SaveResumeContactDetails"

        private companion object {
            /**
             * A number without a country code is read as American, which is where most of the people who use
             * this service are.
             */
            const val DEFAULT_REGION = "US"
            const val PHONE_FIELD = "phone"
            const val PHONE_CANNOT_BE_READ = "cannot_be_read"
        }
    }
}
