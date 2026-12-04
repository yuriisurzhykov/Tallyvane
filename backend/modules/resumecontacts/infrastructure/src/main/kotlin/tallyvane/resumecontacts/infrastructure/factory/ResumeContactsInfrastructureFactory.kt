package tallyvane.resumecontacts.infrastructure.factory

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.llm.masking.PersonalValuesProvider
import tallyvane.resumecontacts.application.port.phone.PhoneNumberReader
import tallyvane.resumecontacts.application.port.storage.ResumeContactDetailsRepository
import tallyvane.resumecontacts.infrastructure.libphonenumber.LibphonenumberPhoneNumberReader
import tallyvane.resumecontacts.infrastructure.masking.ResumeContactPersonalValuesProvider
import tallyvane.resumecontacts.infrastructure.persistence.PostgresResumeContactDetailsRepository

/**
 * Hands out what `resumecontacts` keeps its details in, as the port its application layer speaks to (§4.3).
 *
 * The adapter runs inside a transaction the caller opened, so it holds no connection and building it needs no database.
 */
public class ResumeContactsInfrastructureFactory {
    /**
     * Where the contact details of each account are kept.
     */
    public fun repository(): ResumeContactDetailsRepository = PostgresResumeContactDetailsRepository()

    /**
     * Reads a typed phone number and gives it back in E.164, or refuses it, with libphonenumber.
     */
    public fun phoneNumbers(): PhoneNumberReader = LibphonenumberPhoneNumberReader()

    /**
     * The personal values of an account, which the model layer hides from the model. Read in [bookkeeping], a
     * transaction of its own.
     */
    public fun personalValues(
        repository: ResumeContactDetailsRepository,
        bookkeeping: TransactionRunner,
    ): PersonalValuesProvider = ResumeContactPersonalValuesProvider(repository, bookkeeping)

    override fun toString(): String = "ResumeContactsInfrastructureFactory(schema=resumecontacts)"
}
