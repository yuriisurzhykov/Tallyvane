package tallyvane.resume.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * The JSON the spec `write_resume_lines@1` takes: the facts a resume line may be written from, each by its short id
 * such as "f1". The person's quotes and the database ids never appear in it.
 */
@Serializable
internal data class ResumeWritingModelInput(val facts: List<ResumeFactModelInput>) {
    override fun toString(): String = "ResumeWritingModelInput(${facts.size})"
}
