package tallyvane.jobpreferences.infrastructure.factory

import tallyvane.jobpreferences.application.port.storage.JobSearchPreferencesRepository
import tallyvane.jobpreferences.infrastructure.persistence.PostgresJobSearchPreferencesRepository

/**
 * Hands out what `jobpreferences` keeps its preferences in, as the port its application layer speaks to (§4.3).
 *
 * The adapter runs inside a transaction the caller opened, so it holds no connection and building it needs no database.
 */
public class JobPreferencesInfrastructureFactory {
    /**
     * Where the job preferences of each account are kept.
     */
    public fun preferences(): JobSearchPreferencesRepository = PostgresJobSearchPreferencesRepository()

    override fun toString(): String = "JobPreferencesInfrastructureFactory(schema=jobpreferences)"
}
