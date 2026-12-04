package tallyvane.resume.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * The JSON the spec `write_resume_lines@1` answers with: the lines written, one for each fact. The headline is part of
 * the answer's shape, but it is never used, so it is not read further than its presence. The lines are model text and
 * never appear in [toString].
 */
@Serializable
internal data class ResumeWritingModelAnswer(val headline: String? = null, val lines: List<ResumeLineModelAnswer>) {
    override fun toString(): String = "ResumeWritingModelAnswer(${lines.size})"
}
