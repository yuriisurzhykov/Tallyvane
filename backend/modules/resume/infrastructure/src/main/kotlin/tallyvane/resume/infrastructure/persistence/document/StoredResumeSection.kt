package tallyvane.resume.infrastructure.persistence.document

import kotlinx.serialization.Serializable

/**
 * The JSON shape of one section of a resume copy: its id as text, its workplace id as text or null, its heading and
 * period, and its lines in their order.
 */
@Serializable
internal data class StoredResumeSection(
    val id: String,
    val workplaceId: String?,
    val heading: String,
    val period: String,
    val lines: List<StoredResumeLine>,
) {
    override fun toString(): String = "StoredResumeSection(${lines.size} lines)"
}
