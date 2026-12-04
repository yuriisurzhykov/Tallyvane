package tallyvane.jobapplications.infrastructure.factory

import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.infrastructure.persistence.PostgresJobApplicationRepository

/**
 * Hands out the adapters of `jobapplications` as the ports its application layer speaks to.
 */
public class JobApplicationsInfrastructureFactory {
    /**
     * Where applications and their history are kept.
     */
    public fun applications(): JobApplicationRepository = PostgresJobApplicationRepository()

    override fun toString(): String = "JobApplicationsInfrastructureFactory(schema=jobapplications)"
}
