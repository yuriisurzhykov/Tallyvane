package tallyvane.resume.infrastructure.persistence.document

import kotlinx.serialization.Serializable

/**
 * The JSON shape of a resume copy at the top: its header, headline, skills, sections and template key.
 */
@Serializable
internal data class StoredResumeDocument(
    val header: StoredResumeHeader,
    val headline: String,
    val skills: List<String>,
    val sections: List<StoredResumeSection>,
    val template: String,
) {
    override fun toString(): String = "StoredResumeDocument(${sections.size} sections)"
}
