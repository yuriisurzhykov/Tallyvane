package tallyvane.resume.infrastructure.factory

import tallyvane.platform.llm.core.Model
import tallyvane.resume.application.port.model.ResumeLineWriter
import tallyvane.resume.application.port.storage.ResumeRepository
import tallyvane.resume.infrastructure.model.LanguageModelResumeLineWriter
import tallyvane.resume.infrastructure.persistence.PostgresResumeRepository

/**
 * Hands out the adapters of `resume` as the ports its application layer speaks to.
 */
public class ResumeInfrastructureFactory {
    /**
     * Where the resumes of people are kept, with their sections and lines, in the `resume` schema.
     */
    public fun resumes(): ResumeRepository = PostgresResumeRepository()

    /**
     * Writes the lines of a resume and rewrites one line by the person's instruction, with [model].
     */
    public fun resumeLineWriter(model: Model): ResumeLineWriter = LanguageModelResumeLineWriter(model)

    override fun toString(): String = "ResumeInfrastructureFactory(schema=resume)"
}
