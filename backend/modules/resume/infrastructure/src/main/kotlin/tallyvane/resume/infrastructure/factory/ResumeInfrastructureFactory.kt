package tallyvane.resume.infrastructure.factory

import tallyvane.resume.application.port.storage.ResumeRepository
import tallyvane.resume.infrastructure.persistence.PostgresResumeRepository

/**
 * Hands out the adapters of `resume` as the ports its application layer speaks to.
 */
public class ResumeInfrastructureFactory {
    /**
     * Where the resumes of people are kept, with their sections and lines, in the `resume` schema.
     */
    public fun resumes(): ResumeRepository = PostgresResumeRepository()

    override fun toString(): String = "ResumeInfrastructureFactory(schema=resume)"
}
