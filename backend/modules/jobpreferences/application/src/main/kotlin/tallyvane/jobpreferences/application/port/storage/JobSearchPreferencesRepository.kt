package tallyvane.jobpreferences.application.port.storage

import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import kotlin.uuid.Uuid

/**
 * Where the job preferences of each account are kept, one set per account.
 *
 * Methods run inside the transaction of the use case that calls them and open none of their own.
 */
public interface JobSearchPreferencesRepository {
    /**
     * The preferences of [account], or null when it never saved any.
     */
    public fun find(account: Uuid): JobSearchPreferences?

    /**
     * Keeps [preferences] for their account, replacing what was kept before.
     */
    public fun save(preferences: JobSearchPreferences)

    /**
     * Forgets the preferences of [account] and nothing else.
     */
    public fun eraseOf(account: Uuid)
}
