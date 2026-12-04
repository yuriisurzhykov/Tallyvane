package tallyvane.jobapplications.application.port.storage

import tallyvane.jobapplications.domain.tracking.JobApplication
import kotlin.uuid.Uuid

/**
 * Where applications and their history are kept.
 *
 * Methods run inside the transaction of the use case or subscriber that calls them and open none of their own.
 */
public interface JobApplicationRepository {
    /**
     * The application with [id], or null when there is none.
     */
    public fun find(id: Uuid): JobApplication?

    /**
     * The application of [account] for the vacancy [vacancyId], or null when the vacancy has none.
     */
    public fun findByVacancy(account: Uuid, vacancyId: Uuid): JobApplication?

    /**
     * Every application of [account]. When [companyQuery] is given, only those whose company contains it, ignoring
     * case.
     */
    public fun ofAccount(account: Uuid, companyQuery: String?): List<JobApplication>

    /**
     * Keeps [application]: its row is written, and each history line it holds that is not kept yet is added.
     */
    public fun save(application: JobApplication)

    /**
     * Forgets every application of [account] and its history, and nothing else.
     */
    public fun eraseOf(account: Uuid)
}
