package tallyvane.resume.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * The JSON the spec `rewrite_resume_line@1` takes: the line as it reads now, the person's instruction and the facts the
 * line may rest on. The line and the instruction are data, so the spec's instructions never contain them.
 */
@Serializable
internal data class ResumeRewritingModelInput(
    val line: String,
    val instruction: String,
    val facts: List<ResumeFactModelInput>,
) {
    override fun toString(): String = "ResumeRewritingModelInput(${facts.size})"
}
