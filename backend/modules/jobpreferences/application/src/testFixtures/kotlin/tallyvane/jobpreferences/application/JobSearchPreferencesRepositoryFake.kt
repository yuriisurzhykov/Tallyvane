package tallyvane.jobpreferences.application

import tallyvane.jobpreferences.application.port.storage.JobSearchPreferencesRepository
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import kotlin.uuid.Uuid

/**
 * An in-memory repository for the tests of the use cases, keeping one set of preferences per account.
 */
class JobSearchPreferencesRepositoryFake : JobSearchPreferencesRepository {
    private val kept = linkedMapOf<Uuid, JobSearchPreferences>()

    override fun find(account: Uuid): JobSearchPreferences? = kept[account]

    override fun save(preferences: JobSearchPreferences) {
        val capture = AccountCapture()
        preferences.writeTo(capture)
        kept[checkNotNull(capture.account)] = preferences
    }

    override fun eraseOf(account: Uuid) {
        kept.remove(account)
    }

    override fun toString(): String = "JobSearchPreferencesRepositoryFake(${kept.size})"

    /**
     * Learns the account of a set of preferences, since the port's [save] is not told it.
     */
    private class AccountCapture : JobSearchPreferences.Record {
        var account: Uuid? = null

        override fun preferences(account: Uuid, salaryFromCents: Long?) {
            this.account = account
        }

        override fun region(name: String) {}

        override fun position(name: String) {}

        override fun toString(): String = "AccountCapture"
    }
}
